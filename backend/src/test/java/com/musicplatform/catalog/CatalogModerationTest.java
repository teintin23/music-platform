package com.musicplatform.catalog;

import com.musicplatform.catalog.api.CatalogModerationApi;
import com.musicplatform.catalog.api.dto.AdminSongRow;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogModerationTest extends CatalogTestBase {

    @Autowired CatalogModerationApi moderation;

    private int admin;
    private int artist;
    private int genre;

    @BeforeEach
    void data() {
        admin = admin();
        artist = artist("Zyx artist");
        genre = genre("T-Genre");
    }

    @Test
    @DisplayName("US-12-AC2 danh sách lọc theo từ khoá và trạng thái removed; không truyền removed thì có cả hai")
    void lists_filterByKeywordAndRemoved() {
        int active = song("Zyx active", artist, genre, null);
        int removed = song("zyx removed", artist, genre, null);
        song("Other", artist, genre, null);
        remove("song", removed);
        int album = album(artist, "Zyx album");
        remove("album", album);

        assertThat(songIds(null)).containsExactlyInAnyOrder(active, removed);
        assertThat(songIds(true)).containsExactly(removed);
        assertThat(songIds(false)).containsExactly(active);
        assertThat(moderation.listAlbums("ZYX", true, 0, 20).items()).singleElement()
                .satisfies(r -> assertThat(r.album().id()).isEqualTo(album));
        assertThat(moderation.listAlbums("zyx", false, 0, 20).items()).isEmpty();
        assertThat(moderation.listArtists("zyx", null, 0, 20).items()).singleElement().satisfies(r -> {
            assertThat(r.artist().id()).isEqualTo(artist);
            assertThat(r.username()).startsWith("t_");
            assertThat(r.removedBy()).isNull();
        });
        assertThat(moderation.listSongs("100%_zyx", null, 0, 20).items()).isEmpty();
    }

    @Test
    @DisplayName("US-12-AC3 gỡ bài: ghi ai gỡ và lúc nào, bài biến mất với listener, admin vẫn thấy (Rule 28)")
    void removeSong_recordsAdminAndHidesSong_rule28() throws Exception {
        int song = song("Zyx", artist, genre, null);
        moderation.removeSong(song, admin);

        AdminSongRow row = moderation.listSongs("zyx", true, 0, 20).items().getFirst();
        assertThat(row.removedBy()).isEqualTo(admin);
        assertThat(Duration.between(LocalDateTime.parse(row.removedTime()), LocalDateTime.now()).abs())
                .isLessThan(Duration.ofMinutes(5));
        assertThat(row.genres()).extracting(GenreDto::id).containsExactly(genre);

        mvc.perform(get("/api/catalog/songs/{id}", song)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/songs/newest")).andExpect(jsonPath("$.items[*].id", not(hasItem(song))));
        mvc.perform(get("/api/catalog/genres/{id}/songs", genre)).andExpect(jsonPath("$.items", hasSize(0)));
        mvc.perform(get("/api/catalog/artists/{id}", artist)).andExpect(jsonPath("$.singles", hasSize(0)));
        mvc.perform(get("/api/search?q=zyx")).andExpect(jsonPath("$.songs", hasSize(0)));
    }

    @Test
    @DisplayName("Gỡ lần hai giữ nguyên admin đã gỡ đầu tiên (Rule 28)")
    void removeSong_twice_keepsFirstAdmin_rule28() {
        int song = song("Zyx", artist, genre, null);
        moderation.removeSong(song, admin);
        moderation.removeSong(song, admin());
        assertThat(moderation.listSongs("zyx", true, 0, 20).items().getFirst().removedBy()).isEqualTo(admin);
    }

    @Test
    @DisplayName("US-12-AC4 khôi phục: removed_by, removed_time về null và bài hiện lại")
    void restoreSong_showsSongAgain() throws Exception {
        int song = song("Zyx", artist, genre, null);
        moderation.removeSong(song, admin);
        moderation.restoreSong(song);
        assertThat(count("select count(*) from song where song_id = ? and removed_by is null and removed_time is null",
                song)).isOne();
        mvc.perform(get("/api/catalog/songs/{id}", song)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("US-12-AC5 gỡ album hoặc artist thì ẩn mọi bài liên quan, khôi phục thì hiện lại (Rule 28)")
    void removeAlbumOrArtist_hidesTheirSongs_rule28() throws Exception {
        int album = album(artist, "Zyx album");
        int onAlbum = song("On album", artist, genre, album);
        int single = song("Single", artist, genre, null);

        moderation.removeAlbum(album, admin);
        mvc.perform(get("/api/catalog/songs/{id}", onAlbum)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/songs/{id}", single)).andExpect(status().isOk());
        moderation.restoreAlbum(album);
        mvc.perform(get("/api/catalog/songs/{id}", onAlbum)).andExpect(status().isOk());

        moderation.removeArtist(artist, admin);
        mvc.perform(get("/api/catalog/songs/{id}", onAlbum)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/songs/{id}", single)).andExpect(status().isNotFound());
        assertThat(count("select count(*) from song where song_id in (?, ?) and removed_time is not null",
                onAlbum, single)).isZero();
        moderation.restoreArtist(artist);
        mvc.perform(get("/api/catalog/songs/{id}", single)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("US-12-AC6 sửa bài: đổi tên, genre được lưu; genre rỗng trả GENRE_REQUIRED (Rule 5)")
    void updateSong_rule5() {
        int song = song("Zyx", artist, genre, null);
        int rock = genre("T-Rock");
        assertCode(ErrorCode.GENRE_REQUIRED, () -> moderation.updateSong(song, null, List.of()));

        moderation.updateSong(song, "Zyx new", List.of(rock));
        AdminSongRow row = moderation.listSongs("zyx new", null, 0, 20).items().getFirst();
        assertThat(row.genres()).extracting(GenreDto::id).containsExactly(rock);

        assertCode(ErrorCode.VALIDATION_FAILED, () -> moderation.updateArtist(artist, " "));
        assertCode(ErrorCode.NOT_FOUND, () -> moderation.updateAlbum(0, "x"));
        assertCode(ErrorCode.NOT_FOUND, () -> moderation.removeSong(0, admin));
    }

    @Test
    @DisplayName("US-12-AC7 tên genre đã có (không phân biệt hoa thường) trả GENRE_NAME_TAKEN (Rule 11)")
    void genreName_isUnique_rule11() {
        assertCode(ErrorCode.GENRE_NAME_TAKEN, () -> moderation.createGenre("t-genre"));
        GenreDto created = moderation.createGenre(" T-New ");
        assertThat(created.name()).isEqualTo("T-New");
        assertCode(ErrorCode.GENRE_NAME_TAKEN, () -> moderation.renameGenre(created.id(), "T-Genre"));
        assertThat(moderation.renameGenre(created.id(), "t-new").name()).isEqualTo("t-new");
    }

    @Test
    @DisplayName("US-12-AC8 genre còn bài dùng (kể cả bài đã gỡ) không xoá được; genre trống thì xoá được (Rule 11)")
    void deleteGenre_inUse_rule11() {
        remove("song", song("Zyx", artist, genre, null));
        assertCode(ErrorCode.GENRE_IN_USE, () -> moderation.deleteGenre(genre));
        assertThat(moderation.listGenres()).filteredOn(g -> g.id() == genre).singleElement()
                .satisfies(g -> assertThat(g.songCount()).isOne());

        int unused = genre("T-Unused");
        moderation.deleteGenre(unused);
        assertThat(count("select count(*) from genre where genre_id = ?", unused)).isZero();
    }

    private List<Integer> songIds(Boolean removed) {
        return moderation.listSongs("ZYX", removed, 0, 20).items().stream().map(r -> r.song().id()).toList();
    }

    private static void assertCode(ErrorCode code, ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ApiException.class,
                e -> assertThat(e.code()).isEqualTo(code));
    }
}
