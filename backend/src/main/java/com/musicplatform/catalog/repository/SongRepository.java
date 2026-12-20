package com.musicplatform.catalog.repository;

import com.musicplatform.catalog.entity.Song;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Mọi query fetch sẵn album để map ra SongSummary không phát sinh N+1. */
public interface SongRepository extends JpaRepository<Song, Integer> {

    /** Rule 28: bài, album chứa bài và main artist đều chưa bị gỡ. Cần alias s (Song) và al (album, left join). */
    String VISIBLE = """
             s.removedTime is null
             and (al.id is null or al.removedTime is null)
             and exists (select 1 from SongArtist m
                         where m.songId = s.id and m.creditRole = 'main' and m.artist.removedTime is null)
            """;

    @Query(value = "select s from Song s left join fetch s.album al where" + VISIBLE
            + "order by s.uploadedTime desc, s.id desc",
            countQuery = "select count(s) from Song s left join s.album al where" + VISIBLE)
    Page<Song> findNewest(Pageable pageable);

    @Query(value = "select s from Song s left join fetch s.album al where" + VISIBLE
            + "and exists (select 1 from SongGenre g where g.songId = s.id and g.genreId = :genreId) "
            + "order by s.uploadedTime desc, s.id desc",
            countQuery = "select count(s) from Song s left join s.album al where" + VISIBLE
                    + "and exists (select 1 from SongGenre g where g.songId = s.id and g.genreId = :genreId)")
    Page<Song> findByGenre(int genreId, Pageable pageable);

    @Query("select s from Song s left join fetch s.album al where" + VISIBLE + "and s.id in :ids")
    List<Song> findVisible(Collection<Integer> ids);

    @Query("select s.duration from Song s left join s.album al where" + VISIBLE + "and s.id = :id")
    Optional<Integer> findVisibleDuration(int id);

    @Query("select s from Song s join fetch s.album al where" + VISIBLE
            + "and al.id = :albumId order by s.uploadedTime, s.id")
    List<Song> findByAlbum(int albumId);

    /** Single của artist (main, không thuộc album) và bài artist là featured, trong một query. */
    @Query("select s from Song s left join fetch s.album al where" + VISIBLE
            + """
            and exists (select 1 from SongArtist c where c.songId = s.id and c.artistId = :artistId
                        and (c.creditRole = 'featured' or al.id is null))
            order by s.uploadedTime desc, s.id desc
            """)
    List<Song> findSinglesAndAppearances(int artistId);

    /** Mọi bài artist được credit, main hoặc featured. */
    @Query("select s from Song s left join fetch s.album al where" + VISIBLE
            + """
            and exists (select 1 from SongArtist c where c.songId = s.id and c.artistId = :artistId)
            order by s.uploadedTime desc, s.id desc
            """)
    List<Song> findCredited(int artistId);

    @Query("select s from Song s left join fetch s.album al where" + VISIBLE
            + """
            and s.title ilike :contains escape '!'
            order by case when s.title ilike :startsWith escape '!' then 0 else 1 end, s.title, s.id
            """)
    List<Song> search(String contains, String startsWith, Limit limit);

    // --- admin: thấy cả item đã gỡ ---

    @Query(value = "select s from Song s left join fetch s.album where s.title ilike :contains escape '!'"
            + AdminFilter.SONG + "order by s.uploadedTime desc, s.id desc",
            countQuery = "select count(s) from Song s where s.title ilike :contains escape '!'" + AdminFilter.SONG)
    Page<Song> findForAdmin(String contains, boolean withRemoved, boolean withActive, Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "update song set removed_by = :adminId, removed_time = now() "
            + "where song_id = :id and removed_time is null", nativeQuery = true)
    void remove(int id, int adminId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Song s set s.removedBy = null, s.removedTime = null where s.id = :id")
    void restore(int id);
}
