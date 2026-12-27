package com.musicplatform.catalog;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.library.api.FollowQueryApi;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CatalogBrowseApiTest extends CatalogTestBase {

    @Autowired CatalogQueryApi catalog;
    @MockitoBean FollowQueryApi follows;

    @Test
    @DisplayName("US-05-AC1 newest xếp theo uploaded_time giảm dần, mặc định 20 bài/trang (Rule 10)")
    void newest_sortsByUploadedTimeDesc_rule10() throws Exception {
        int a = artist("A");
        int g = genre("T-Genre");
        for (int i = 0; i < 19; i++) {
            song("Filler " + i, a, g, null);
        }
        int older = song("Older", a, g, null);
        int newer = song("Newer", a, g, null);
        jdbc.update("update song set uploaded_time = now() + interval '2 days' where song_id = ?", older);
        jdbc.update("update song set uploaded_time = now() + interval '3 days' where song_id = ?", newer);

        mvc.perform(get("/api/catalog/songs/newest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.items", hasSize(20)))
                .andExpect(jsonPath("$.items[0].id").value(newer))
                .andExpect(jsonPath("$.items[1].id").value(older));
    }

    @Test
    @DisplayName("US-05-AC2 bài bị gỡ, thuộc album bị gỡ hoặc main artist bị gỡ thì ẩn hoàn toàn (Rule 28)")
    void removedSongAlbumOrMainArtist_isHidden_rule28() throws Exception {
        int g = genre("T-Genre");
        int a = artist("A");
        int gone = artist("Gone");
        int album = album(a, "Album");
        int visible = song("Visible", a, g, null);
        int removedSong = song("Removed", a, g, null);
        int inRemovedAlbum = song("In album", a, g, album);
        int byRemovedArtist = song("By removed", gone, g, null);
        remove("song", removedSong);
        remove("album", album);
        remove("artist", gone);

        for (int id : List.of(removedSong, inRemovedAlbum, byRemovedArtist)) {
            mvc.perform(get("/api/catalog/songs/{id}", id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("NOT_FOUND"));
            mvc.perform(get("/api/catalog/songs/newest?size=100"))
                    .andExpect(jsonPath("$.items[*].id", not(hasItem(id))));
            assertThat(catalog.findSong(id)).isEmpty();
            assertThat(catalog.findDurationSec(id)).isEmpty();
        }
        mvc.perform(get("/api/catalog/genres/{id}/songs", g))
                .andExpect(jsonPath("$.items[*].id", contains(visible)))
                .andExpect(jsonPath("$.totalItems").value(1));
        assertThat(catalog.findSongs(List.of(visible, removedSong, inRemovedAlbum, byRemovedArtist)))
                .containsOnlyKeys(visible);
        assertThat(catalog.isArtist(gone)).isFalse();
        assertThat(catalog.findArtists(List.of(a, gone))).containsOnlyKeys(a);
    }

    @Test
    @DisplayName("US-05-AC3 danh sách genre kèm songCount, chỉ đếm bài đang hiển thị")
    void genres_countVisibleSongs() throws Exception {
        int a = artist("A");
        int g = genre("T-Genre");
        int empty = genre("T-Empty");
        song("One", a, g, null);
        remove("song", song("Two", a, g, null));

        mvc.perform(get("/api/catalog/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + g + ")].songCount").value(1))
                .andExpect(jsonPath("$[?(@.id == " + empty + ")].songCount").value(0));
    }

    @Test
    @DisplayName("SongSummary: main đứng đầu, ảnh lấy từ album khi bài không có, giờ upload đúng như trong DB")
    void songDetail_matchesContract_rule9() throws Exception {
        int main = artist("Zed");
        int feat = artist("Abe");
        int g = genre("T-Genre");
        int album = album(main, "Album");
        int id = song("Collab", main, g, album, feat);
        jdbc.update("update song set uploaded_time = timestamp '2026-12-14 09:30:00' where song_id = ?", id);

        mvc.perform(get("/api/catalog/songs/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.durationSec").value(30))
                .andExpect(jsonPath("$.audioUrl").value("http://storage/songs/x.mp3"))
                .andExpect(jsonPath("$.coverUrl").value("http://storage/covers/album"))
                .andExpect(jsonPath("$.album.id").value(album))
                .andExpect(jsonPath("$.artists[*].name", contains("Zed", "Abe")))
                .andExpect(jsonPath("$.artists[0].role").value("main"))
                .andExpect(jsonPath("$.artists[1].role").value("featured"))
                .andExpect(jsonPath("$.genres[0].id").value(g))
                .andExpect(jsonPath("$.uploadedTime").value("2026-12-14T09:30:00"));
        assertThat(catalog.findSong(id).orElseThrow().uploadedTime()).isEqualTo(LocalDateTime.of(2026, 12, 14, 9, 30));
    }

    @Test
    @DisplayName("URL ảnh ngoài trong dữ liệu demo được trả nguyên, không ký presigned")
    void externalImageUrl_isReturnedAsIs() throws Exception {
        int a = artist("A");
        jdbc.update("update artist set avatar_url = 'https://cdn.example.com/a.jpg' where artist_id = ?", a);

        mvc.perform(get("/api/catalog/artists/{id}", a))
                .andExpect(jsonPath("$.avatarUrl").value("https://cdn.example.com/a.jpg"));
    }

    @Test
    @DisplayName("US-10-AC1 trang artist: follower, album mới nhất trước, single, appears on (Rule 6)")
    void artistDetail_groupsAlbumsSinglesAppearances_rule6() throws Exception {
        int me = artist("Me");
        int other = artist("Other");
        int g = genre("T-Genre");
        int album1 = album(me, "First");
        int album2 = album(me, "Second");
        song("In album", me, g, album1);
        int single = song("Single", me, g, null);
        int guest = song("Guest", other, g, null, me);
        int guestOnAlbum = song("Guest on album", other, g, album(other, "Theirs"), me);
        when(follows.countFollowers(me)).thenReturn(7L);

        mvc.perform(get("/api/catalog/artists/{id}", me))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Me"))
                .andExpect(jsonPath("$.followerCount").value(7))
                .andExpect(jsonPath("$.albums[*].id", contains(album2, album1)))
                .andExpect(jsonPath("$.albums[1].songCount").value(1))
                .andExpect(jsonPath("$.singles[*].id", contains(single)))
                .andExpect(jsonPath("$.singles[0].album", nullValue()))
                .andExpect(jsonPath("$.appearsOn[*].id", contains(guestOnAlbum, guest)));
    }

    @Test
    @DisplayName("US-10-AC3 bài theo genre được phân trang")
    void genreSongs_arePaged() throws Exception {
        int a = artist("A");
        int g = genre("T-Genre");
        for (int i = 0; i < 21; i++) {
            song("Song " + i, a, g, null);
        }
        mvc.perform(get("/api/catalog/genres/{id}/songs?page=1", g))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.totalItems").value(21))
                .andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/catalog/genres/{id}/songs", 0)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("US-10-AC4 artist hoặc album đã gỡ trả 404; gỡ artist thì album của họ cũng 404 (Rule 28)")
    void removedArtistOrAlbum_returns404_rule28() throws Exception {
        int a = artist("A");
        int album = album(a, "Album");
        int b = artist("B");
        int albumOfB = album(b, "B album");
        remove("album", album);
        remove("artist", b);

        mvc.perform(get("/api/catalog/albums/{id}", album)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/artists/{id}", a)).andExpect(jsonPath("$.albums", hasSize(0)));
        mvc.perform(get("/api/catalog/artists/{id}", b)).andExpect(status().isNotFound());
        mvc.perform(get("/api/catalog/albums/{id}", albumOfB)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("US-10-AC2 album trả danh sách bài theo thứ tự đăng")
    void album_listsSongsInUploadOrder() throws Exception {
        int a = artist("A");
        int g = genre("T-Genre");
        int album = album(a, "Album");
        int first = song("B first", a, g, album);
        int second = song("A second", a, g, album);

        mvc.perform(get("/api/catalog/albums/{id}", album))
                .andExpect(jsonPath("$.artist.id").value(a))
                .andExpect(jsonPath("$.songCount").value(2))
                .andExpect(jsonPath("$.songs[*].id", contains(first, second)));
    }

    @Test
    @DisplayName("US-10-AC5 danh sách artist theo tên, có phân trang, bỏ artist đã gỡ")
    void artists_sortedByName() throws Exception {
        int second = artist("!! b");
        int first = artist("!! a");
        remove("artist", artist("!! 0"));

        mvc.perform(get("/api/catalog/artists?size=2"))
                .andExpect(jsonPath("$.items[*].id", contains(first, second)))
                .andExpect(jsonPath("$.size").value(2));
    }

    @Test
    @DisplayName("S3-L-02 không N+1: newest và artist detail dùng tối đa 5 câu SQL dù có nhiều bài")
    void newestAndArtistDetail_useAtMostFiveQueries() throws Exception {
        int a = artist("A");
        int g = genre("T-Genre");
        for (int i = 0; i < 10; i++) {
            song("Album song " + i, a, g, album(a, "Album " + i), artist("F" + i));
            song("Single " + i, a, g, null, artist("G" + i));
        }
        assertThat(queriesOf("/api/catalog/songs/newest")).isBetween(1L, 5L);
        assertThat(queriesOf("/api/catalog/artists/" + a)).isBetween(1L, 5L);
    }

    /** Đếm câu SQL qua log DEBUG của JdbcTemplate: mỗi câu được gửi đi ghi đúng một dòng như vậy. */
    private long queriesOf(String url) throws Exception {
        Logger logger = (Logger) LoggerFactory.getLogger(JdbcTemplate.class);
        Level previous = logger.getLevel();
        ListAppender<ILoggingEvent> log = new ListAppender<>();
        log.start();
        logger.addAppender(log);
        logger.setLevel(Level.DEBUG);
        try {
            mvc.perform(get(url)).andExpect(status().isOk());
            return log.list.stream()
                    .filter(e -> e.getFormattedMessage().startsWith("Executing prepared SQL statement"))
                    .count();
        } finally {
            logger.setLevel(previous);
            logger.detachAppender(log);
        }
    }
}
