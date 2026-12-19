package com.musicplatform.catalog.service;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.catalog.api.dto.AlbumRef;
import com.musicplatform.catalog.api.dto.ArtistCredit;
import com.musicplatform.catalog.api.dto.ArtistSummary;
import com.musicplatform.catalog.api.dto.SongSummary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CatalogQueryService implements CatalogQueryApi {

    private final JdbcTemplate jdbcTemplate;
    private final String storageBaseUrl;

    public CatalogQueryService(
        JdbcTemplate jdbcTemplate,
        @Value("${app.storage.public-base-url:http://localhost:9000/music}") String storageBaseUrl
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.storageBaseUrl = storageBaseUrl;
    }

    @Override
    public boolean isArtist(int userId) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM artist WHERE artist_id = ? AND removed_time IS NULL",
            Integer.class,
            userId
        );

        return count != null && count > 0;
    }

    @Override
    public Optional<SongSummary> findSong(int songId) {
        return Optional.ofNullable(findSongs(List.of(songId)).get(songId));
    }

    @Override
    public Map<Integer, SongSummary> findSongs(Collection<Integer> songIds) {
        if (songIds == null || songIds.isEmpty()) {
            return Map.of();
        }

        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(songIds));
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));

        String sql = """
            SELECT
                s.song_id,
                s.title,
                s.duration,
                s.file_url,
                s.uploaded_time,
                s.album_id,
                al.title AS album_title
            FROM song s
            LEFT JOIN album al ON s.album_id = al.album_id
            WHERE s.song_id IN (%s)
              AND s.removed_time IS NULL
              AND (s.album_id IS NULL OR al.removed_time IS NULL)
              AND NOT EXISTS (
                  SELECT 1
                  FROM song_artist sa
                  JOIN artist a ON sa.artist_id = a.artist_id
                  WHERE sa.song_id = s.song_id
                    AND sa.credit_role = 'main'
                    AND a.removed_time IS NOT NULL
              )
            """.formatted(placeholders);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, ids.toArray());

        if (rows.isEmpty()) {
            return Map.of();
        }

        Map<Integer, List<ArtistCredit>> credits = findArtistCredits(ids);
        Map<Integer, SongSummary> result = new HashMap<>();

        for (Map<String, Object> row : rows) {
            int songId = ((Number) row.get("song_id")).intValue();

            AlbumRef album = null;
            if (row.get("album_id") != null) {
                album = new AlbumRef(
                    ((Number) row.get("album_id")).intValue(),
                    (String) row.get("album_title")
                );
            }

            SongSummary song = new SongSummary(
                songId,
                (String) row.get("title"),
                ((Number) row.get("duration")).intValue(),
                null,
                toUrl((String) row.get("file_url")),
                album,
                credits.getOrDefault(songId, List.of()),
                toLocalDateTime(row.get("uploaded_time"))
            );

            result.put(songId, song);
        }

        return result;
    }

    @Override
    public Optional<Integer> findDurationSec(int songId) {
        List<Integer> durations = jdbcTemplate.queryForList(
            "SELECT duration FROM song WHERE song_id = ? AND removed_time IS NULL",
            Integer.class,
            songId
        );

        return durations.stream().findFirst();
    }

    @Override
    public Map<Integer, ArtistSummary> findArtists(Collection<Integer> artistIds) {
        if (artistIds == null || artistIds.isEmpty()) {
            return Map.of();
        }

        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(artistIds));
        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));

        String sql = """
            SELECT artist_id, artist_name
            FROM artist
            WHERE artist_id IN (%s)
              AND removed_time IS NULL
            """.formatted(placeholders);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, ids.toArray());

        Map<Integer, ArtistSummary> result = new HashMap<>();

        for (Map<String, Object> row : rows) {
            int artistId = ((Number) row.get("artist_id")).intValue();

            result.put(
                artistId,
                new ArtistSummary(
                    artistId,
                    (String) row.get("artist_name"),
                    null
                )
            );
        }

        return result;
    }

    private Map<Integer, List<ArtistCredit>> findArtistCredits(List<Integer> songIds) {
        String placeholders = String.join(",", Collections.nCopies(songIds.size(), "?"));

        String sql = """
            SELECT
                sa.song_id,
                sa.artist_id,
                sa.credit_role,
                a.artist_name
            FROM song_artist sa
            JOIN artist a ON sa.artist_id = a.artist_id
            WHERE sa.song_id IN (%s)
              AND a.removed_time IS NULL
            ORDER BY
                CASE sa.credit_role
                    WHEN 'main' THEN 0
                    ELSE 1
                END,
                a.artist_name
            """.formatted(placeholders);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, songIds.toArray());

        Map<Integer, List<ArtistCredit>> result = new HashMap<>();

        for (Map<String, Object> row : rows) {
            int songId = ((Number) row.get("song_id")).intValue();

            ArtistCredit credit = new ArtistCredit(
                ((Number) row.get("artist_id")).intValue(),
                (String) row.get("artist_name"),
                (String) row.get("credit_role")
            );

            result.computeIfAbsent(songId, key -> new ArrayList<>()).add(credit);
        }

        return result;
    }

    private String toUrl(String key) {
        if (key == null) {
            return null;
        }

        if (key.startsWith("http://") || key.startsWith("https://")) {
            return key;
        }

        return storageBaseUrl + "/" + key.replaceFirst("^/", "");
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime;
        }

        if (value instanceof java.sql.Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }

        if (value instanceof java.time.OffsetDateTime offsetDateTime) {
            return offsetDateTime.toLocalDateTime();
        }

        return LocalDateTime.parse(value.toString());
    }
}