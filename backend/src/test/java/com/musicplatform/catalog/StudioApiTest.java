package com.musicplatform.catalog;

import com.musicplatform.playback.api.PlaybackQueryApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class StudioApiTest extends CatalogTestBase {

    private static final int MB = 1024 * 1024;

    @MockitoBean PlaybackQueryApi playback;

    private int me;
    private int other;
    private int pop;
    private int indie;

    @BeforeEach
    void data() {
        me = artist("Me");
        other = artist("Other");
        pop = genre("T-Pop");
        indie = genre("T-Indie");
    }

    // ---------------------------------------------------------------- US-03

    @Test
    @DisplayName("US-03-AC1 listener tạo profile: artist_id = user_id, /users/me trả artistId (Rule 4)")
    void createProfile_listener_returns201_rule4() throws Exception {
        int user = listener();
        createProfile(user, "listener", "  New Artist ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(user))
                .andExpect(jsonPath("$.name").value("New Artist"));
        mvc.perform(get("/api/users/me").with(as(user))).andExpect(jsonPath("$.artistId").value(user));
    }

    @Test
    @DisplayName("US-03-AC2 đã là artist thì 409 và tên cũ giữ nguyên (Rule 4)")
    void createProfile_twice_returns409_rule4() throws Exception {
        createProfile(me, "listener", "Again").andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_ARTIST"));
        assertThat(jdbc.queryForObject("select artist_name from artist where artist_id = ?", String.class, me))
                .isEqualTo("Me");
    }

    @Test
    @DisplayName("US-03-AC3 admin không thể là artist (Rule 1)")
    void createProfile_admin_returns403_rule1() throws Exception {
        int admin = admin();
        createProfile(admin, "admin", "Boss").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ADMIN_CANNOT_BE_ARTIST"));
        assertThat(count("select count(*) from artist where artist_id = ?", admin)).isZero();
    }

    @Test
    @DisplayName("Rule 1: DB cũng chặn artist profile của admin")
    void database_rejectsArtistProfileOfAdmin_rule1() {
        int admin = admin();
        assertThatThrownBy(() -> jdbc.update("insert into artist (artist_id, artist_name) values (?, 'Boss')", admin))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    @DisplayName("US-03-AC4 chưa là artist thì mọi API studio khác trả 403")
    void studio_nonArtist_returns403() throws Exception {
        mvc.perform(get("/api/studio/songs").with(as(listener())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_AN_ARTIST"));
        mvc.perform(get("/api/studio/songs")).andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------------- US-04

    @Test
    @DisplayName("US-04-AC1 upload hợp lệ: 201, mình là main, bài đứng đầu newest (Rule 9, 10)")
    void upload_valid_returns201AndIsNewest_rule9_rule10() throws Exception {
        upload(data("Hello", 30, "[" + pop + "," + indie + "]", "null", "[]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Hello"))
                .andExpect(jsonPath("$.artists[0].id").value(me))
                .andExpect(jsonPath("$.artists[0].role").value("main"))
                .andExpect(jsonPath("$.genres[*].id", containsInAnyOrder(pop, indie)))
                .andExpect(jsonPath("$.audioUrl", startsWith("http://storage/songs/")))
                .andExpect(jsonPath("$.uploadedTime").isNotEmpty());
        mvc.perform(get("/api/catalog/songs/newest?size=1"))
                .andExpect(jsonPath("$.items[0].title").value("Hello"));
    }

    @ParameterizedTest
    @ValueSource(ints = {15, 30})
    @DisplayName("US-04-AC2 15 và 30 giây được chấp nhận")
    void upload_durationAtBounds_isAccepted(int duration) throws Exception {
        upload(data("Hello", duration, "[" + pop + "]", "null", "[]")).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(ints = {14, 31})
    @DisplayName("US-04-AC2 14 và 31 giây bị từ chối, không lưu gì")
    void upload_durationOutOfRange_returns400(int duration) throws Exception {
        upload(data("Hello", duration, "[" + pop + "]", "null", "[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DURATION_OUT_OF_RANGE"));
        assertNothingStored();
    }

    @Test
    @DisplayName("US-04-AC3 file không phải audio/mpeg hoặc hơn 10 MB trả INVALID_AUDIO; đúng 10 MB thì được")
    void upload_notMp3OrTooLarge_returns400() throws Exception {
        String data = data("Hello", 30, "[" + pop + "]", "null", "[]");
        upload(new MockMultipartFile("file", "a.wav", "audio/wav", new byte[10]), data)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_AUDIO"));
        // khai là audio/mpeg nhưng nội dung không phải MP3
        upload(new MockMultipartFile("file", "a.mp3", "audio/mpeg", "not an mp3".getBytes()), data)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_AUDIO"));
        upload(new MockMultipartFile("file", "a.mp3", "audio/mpeg", mp3(10 * MB + 1)), data)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_AUDIO"));
        assertNothingStored();
        upload(new MockMultipartFile("file", "a.mp3", "audio/mpeg", mp3(10 * MB)), data)
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("US-04-AC4 không chọn genre trả GENRE_REQUIRED (Rule 5)")
    void upload_withoutGenre_returns400_rule5() throws Exception {
        for (String genres : new String[]{"[]", "null"}) {
            upload(data("Hello", 30, genres, "null", "[]"))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("GENRE_REQUIRED"));
        }
        assertNothingStored();
    }

    @Test
    @DisplayName("US-04-AC5 có featured: đúng 1 main và 1 featured, kể cả khi tự thêm mình (Rule 8, 9)")
    void upload_withFeatured_hasOneMainOneFeatured_rule8_rule9() throws Exception {
        upload(data("Hello", 30, "[" + pop + "]", "null", "[" + other + "," + me + "," + other + "]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.artists[*].id", contains(me, other)))
                .andExpect(jsonPath("$.artists[*].role", contains("main", "featured")));
    }

    @Test
    @DisplayName("US-04-AC6 album của artist khác trả 403; không album thì là single (Rule 6, 7)")
    void upload_album_rule6_rule7() throws Exception {
        int theirs = album(other, "Theirs");
        int mine = album(me, "Mine");
        upload(data("Hello", 30, "[" + pop + "]", "" + theirs, "[]")).andExpect(status().isForbidden());
        assertNothingStored();
        upload(data("On album", 30, "[" + pop + "]", "" + mine, "[]"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.album.id").value(mine));
        upload(data("Single", 30, "[" + pop + "]", "null", "[]"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.album", nullValue()));
    }

    @Test
    @DisplayName("Upload: tên trống, genre hoặc featured không tồn tại trả VALIDATION_FAILED")
    void upload_invalidReferences_return400() throws Exception {
        for (String data : new String[]{
                data(" ", 30, "[" + pop + "]", "null", "[]"),
                data("x".repeat(151), 30, "[" + pop + "]", "null", "[]"),
                data("Hello", 30, "[0]", "null", "[]"),
                data("Hello", 30, "[" + pop + "]", "null", "[" + listener() + "]")}) {
            upload(data).andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        }
        assertNothingStored();
    }

    // ---------------------------------------------------------------- US-13

    @Test
    @DisplayName("US-13-AC1 tạo album có ảnh bìa, album nằm trong danh sách của mình (Rule 7)")
    void createAlbum_appearsInMyAlbums_rule7() throws Exception {
        mvc.perform(multipart("/api/studio/albums").file(image("cover", 10)).param("title", "My album").with(as(me)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.artist.id").value(me))
                .andExpect(jsonPath("$.songCount").value(0))
                .andExpect(jsonPath("$.coverUrl", startsWith("http://storage/covers/")));
        mvc.perform(get("/api/studio/albums").with(as(me)))
                .andExpect(jsonPath("$[*].title", contains("My album")));
        mvc.perform(get("/api/studio/albums").with(as(other))).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("US-13-AC2 sửa album của người khác trả 403, album không đổi; sửa album mình thì được (Rule 7)")
    void updateAlbum_onlyOwner_rule7() throws Exception {
        int theirs = album(other, "Theirs");
        int mine = album(me, "Mine");
        mvc.perform(multipart(HttpMethod.PATCH, "/api/studio/albums/{id}", theirs).param("title", "Hacked").with(as(me)))
                .andExpect(status().isForbidden());
        assertThat(jdbc.queryForObject("select title from album where album_id = ?", String.class, theirs))
                .isEqualTo("Theirs");

        mvc.perform(multipart(HttpMethod.PATCH, "/api/studio/albums/{id}", mine)
                        .file(image("cover", 10)).param("title", "Renamed").with(as(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Renamed"));
        verify(storage).delete("covers/album");
    }

    @Test
    @DisplayName("US-13-AC3 main artist sửa tên, genre, album, featured; genre rỗng bị từ chối (Rule 5)")
    void updateSong_main_savesChanges_rule5() throws Exception {
        int third = artist("Third");
        int album = album(me, "Mine");
        int song = song("Old", me, pop, null, other);

        patchSong(me, song, "{\"title\":\"New\",\"genreIds\":[" + indie + "],\"albumId\":" + album
                + ",\"featuredArtistIds\":[" + third + "]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New"))
                .andExpect(jsonPath("$.genres[*].id", contains(indie)))
                .andExpect(jsonPath("$.album.id").value(album))
                .andExpect(jsonPath("$.artists[*].id", contains(me, third)));

        patchSong(me, song, "{\"genreIds\":[]}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("GENRE_REQUIRED"));
        // Trigger deferred phải hài lòng với trạng thái sau khi sửa (Rule 5, 8, 9)
        jdbc.execute("set constraints all immediate");
    }

    @Test
    @DisplayName("US-13-AC3 không gửi albumId thì giữ album, gửi null thì thành single (Rule 6)")
    void updateSong_albumIdAbsentOrNull_rule6() throws Exception {
        int album = album(me, "Mine");
        int song = song("Old", me, pop, album, other);
        patchSong(me, song, "{\"title\":\"New\"}")
                .andExpect(jsonPath("$.album.id").value(album))
                .andExpect(jsonPath("$.artists[*].id", contains(me, other)));
        patchSong(me, song, "{\"albumId\":null}").andExpect(jsonPath("$.album", nullValue()));
        patchSong(me, song, "{\"albumId\":" + album(other, "Theirs") + "}").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("US-13-AC4 chỉ là featured hoặc không liên quan thì không sửa được bài (Rule 9)")
    void updateSong_notMain_returns403_rule9() throws Exception {
        int song = song("Theirs", other, pop, null, me);
        patchSong(me, song, "{\"title\":\"Hacked\"}").andExpect(status().isForbidden());
        patchSong(artist("Stranger"), song, "{\"title\":\"Hacked\"}").andExpect(status().isForbidden());
        patchSong(me, 0, "{\"title\":\"x\"}").andExpect(status().isNotFound());
        assertThat(jdbc.queryForObject("select title from song where song_id = ?", String.class, song))
                .isEqualTo("Theirs");
    }

    @Test
    @DisplayName("GET /studio/songs: gồm cả bài mình là featured, streamCount lấy từ PlaybackQueryApi bằng 1 lần gọi")
    void mySongs_includeFeaturedAndStreamCount() throws Exception {
        int mine = song("Mine", me, pop, null);
        int guest = song("Guest", other, pop, null, me);
        song("Unrelated", other, pop, null);
        when(playback.countStreams(List.of(guest, mine))).thenReturn(Map.of(mine, 3L));

        mvc.perform(get("/api/studio/songs").with(as(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(guest, mine)))
                .andExpect(jsonPath("$[0].streamCount").value(0))
                .andExpect(jsonPath("$[1].streamCount").value(3))
                .andExpect(jsonPath("$[1].genres[0].id").value(pop));
        verify(playback).countStreams(any());
    }

    @Test
    @DisplayName("US-13-AC6 đổi nghệ danh và avatar thì trang artist hiện thông tin mới; avatar quá 2 MB bị từ chối")
    void updateProfile_showsOnArtistPage() throws Exception {
        mvc.perform(multipart(HttpMethod.PATCH, "/api/studio/profile")
                        .file(image("avatar", 2 * MB)).param("artistName", "Renamed").with(as(me)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/catalog/artists/{id}", me))
                .andExpect(jsonPath("$.name").value("Renamed"))
                .andExpect(jsonPath("$.avatarUrl", startsWith("http://storage/avatars/")));

        mvc.perform(multipart(HttpMethod.PATCH, "/api/studio/profile").file(image("avatar", 2 * MB + 1)).with(as(me)))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart(HttpMethod.PATCH, "/api/studio/profile")
                        .file(new MockMultipartFile("avatar", "a.svg", "image/svg+xml", new byte[5])).with(as(me)))
                .andExpect(status().isBadRequest());
    }

    // --------------------------------------------------------------- helpers

    private ResultActions createProfile(int user, String role, String name) throws Exception {
        return mvc.perform(post("/api/studio/profile").with(as(user, role))
                .contentType(MediaType.APPLICATION_JSON).content("{\"artistName\":\"" + name + "\"}"));
    }

    private ResultActions upload(String data) throws Exception {
        return upload(new MockMultipartFile("file", "a.mp3", "audio/mpeg", mp3(10)), data);
    }

    private ResultActions upload(MockMultipartFile file, String data) throws Exception {
        return mvc.perform(multipart("/api/studio/songs").file(file)
                .file(new MockMultipartFile("data", "", "application/json", data.getBytes())).with(as(me)));
    }

    private ResultActions patchSong(int user, int songId, String json) throws Exception {
        em.clear();
        return mvc.perform(patch("/api/studio/songs/{id}", songId).with(as(user))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private static MockMultipartFile image(String part, int size) {
        return new MockMultipartFile(part, "a.png", "image/png", new byte[size]);
    }

    private static String data(String title, int duration, String genreIds, String albumId, String featured) {
        return "{\"title\":\"%s\",\"durationSec\":%d,\"genreIds\":%s,\"albumId\":%s,\"featuredArtistIds\":%s}"
                .formatted(title, duration, genreIds, albumId, featured);
    }

    private void assertNothingStored() {
        verify(storage, never()).put(anyString(), any(), anyLong(), anyString());
        assertThat(count("select count(*) from song_artist where artist_id = ?", me)).isZero();
    }
}
