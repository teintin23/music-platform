package com.musicplatform.catalog.api;

import com.musicplatform.catalog.api.dto.AdminAlbumRow;
import com.musicplatform.catalog.api.dto.AdminArtistRow;
import com.musicplatform.catalog.api.dto.AdminSongRow;
import com.musicplatform.catalog.api.dto.GenreAdminRow;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.common.dto.PageResponse;

import java.util.List;

/**
 * Kiểm duyệt catalogue cho module admin. Người gọi tự kiểm quyền admin trước.
 * Tham số null trong update = giữ nguyên. Id không tồn tại → ApiException(NOT_FOUND).
 * Owner: [Linh]. Contract: docs/api/README.md §3, docs/api/admin.md.
 */
public interface CatalogModerationApi {

    /** removed: true = chỉ item đã gỡ, false = chỉ item chưa gỡ, null = tất cả. */
    PageResponse<AdminSongRow> listSongs(String q, Boolean removed, int page, int size);

    PageResponse<AdminAlbumRow> listAlbums(String q, Boolean removed, int page, int size);

    PageResponse<AdminArtistRow> listArtists(String q, Boolean removed, int page, int size);

    /** genreIds rỗng → GENRE_REQUIRED (Rule 5). */
    void updateSong(int songId, String title, List<Integer> genreIds);

    void updateAlbum(int albumId, String title);

    void updateArtist(int artistId, String artistName);

    /** Rule 28. Gỡ item đã gỡ: giữ nguyên người gỡ và thời điểm gỡ đầu tiên. */
    void removeSong(int songId, int adminId);

    void restoreSong(int songId);

    void removeAlbum(int albumId, int adminId);

    void restoreAlbum(int albumId);

    void removeArtist(int artistId, int adminId);

    void restoreArtist(int artistId);

    List<GenreAdminRow> listGenres();

    /** Trùng tên → GENRE_NAME_TAKEN (Rule 11). */
    GenreDto createGenre(String name);

    GenreDto renameGenre(int genreId, String name);

    /** Còn bài dùng (kể cả bài đã gỡ) → GENRE_IN_USE (Rule 11). */
    void deleteGenre(int genreId);
}
