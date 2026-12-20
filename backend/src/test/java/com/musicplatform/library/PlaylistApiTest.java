package com.musicplatform.library;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** S2-HA-01 · US-07 · Rules 15, 16, 28. */
class PlaylistApiTest extends LibraryTestBase {

    // ---- AC1 / Rule 15 -----------------------------------------------------

    @Test
    void create_ownedByCaller_privateByDefault_rule15_ac1() throws Exception {
        int me = user();
        mvc.perform(as(me, json(post("/api/library/playlists"), "{\"name\":\"  Chill  \"}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Chill"))
                .andExpect(jsonPath("$.isPublic").value(false))
                .andExpect(jsonPath("$.songCount").value(0))
                .andExpect(jsonPath("$.owner.id").value(me));
    }

    @Test
    void create_blankOrTooLongName_returns400() throws Exception {
        int me = user();
        mvc.perform(as(me, json(post("/api/library/playlists"), "{\"name\":\"   \"}")))
                .andExpect(status().isBadRequest());
        mvc.perform(as(me, json(post("/api/library/playlists"), "{\"name\":\"" + "x".repeat(101) + "\"}")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_anonymous_returns401() throws Exception {
        mvc.perform(json(post("/api/library/playlists"), "{\"name\":\"x\"}")).andExpect(status().isUnauthorized());
    }

    // ---- AC2 ---------------------------------------------------------------

    @Test
    void update_owner_renamesAndMakesPublic_ac2() throws Exception {
        int me = user();
        int p = playlist(me, false);
        mvc.perform(as(me, json(patch("/api/library/playlists/" + p), "{\"name\":\"New\",\"isPublic\":true}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New"))
                .andExpect(jsonPath("$.isPublic").value(true));
    }

    @Test
    void updateOrDelete_byOtherUser_returns403_ac2() throws Exception {
        int owner = user();
        int other = user();
        int p = playlist(owner, true);
        mvc.perform(as(other, json(patch("/api/library/playlists/" + p), "{\"name\":\"Hack\"}")))
                .andExpect(status().isForbidden());
        mvc.perform(as(other, delete("/api/library/playlists/" + p))).andExpect(status().isForbidden());
        mvc.perform(as(other, json(post("/api/library/playlists/" + p + "/songs"), "{\"songId\":" + song() + "}")))
                .andExpect(status().isForbidden());
    }

    // ---- AC3 ---------------------------------------------------------------

    @Test
    void detail_privateOfOther_returns404_publicIsVisible_ac3() throws Exception {
        int owner = user();
        int other = user();
        int priv = playlist(owner, false);
        int pub = playlist(owner, true);
        mvc.perform(as(other, get("/api/library/playlists/" + priv))).andExpect(status().isNotFound());
        mvc.perform(get("/api/library/playlists/" + priv)).andExpect(status().isNotFound());
        mvc.perform(as(owner, get("/api/library/playlists/" + priv))).andExpect(status().isOk());
        mvc.perform(get("/api/library/playlists/" + pub))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner.id").value(owner));
    }

    // ---- AC4 / Rule 16 -----------------------------------------------------

    @Test
    void addSong_appendsToEnd_thenDuplicateReturns409_rule16_ac4() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int s1 = song();
        int s2 = song();
        mvc.perform(as(me, json(post("/api/library/playlists/" + p + "/songs"), "{\"songId\":" + s1 + "}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.position").value(1));
        mvc.perform(as(me, json(post("/api/library/playlists/" + p + "/songs"), "{\"songId\":" + s2 + "}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.position").value(2))
                .andExpect(jsonPath("$.song.id").value(s2));
        mvc.perform(as(me, json(post("/api/library/playlists/" + p + "/songs"), "{\"songId\":" + s1 + "}")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SONG_ALREADY_IN_PLAYLIST"));
        assertThat(order(p)).containsExactly(s1, s2);
    }

    @Test
    void addSong_removedOrUnknownSong_returns404() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int s = song();
        removeSong(s);
        mvc.perform(as(me, json(post("/api/library/playlists/" + p + "/songs"), "{\"songId\":" + s + "}")))
                .andExpect(status().isNotFound());
        mvc.perform(as(me, json(post("/api/library/playlists/" + p + "/songs"), "{\"songId\":999999999}")))
                .andExpect(status().isNotFound());
    }

    // ---- AC5 ---------------------------------------------------------------

    @Test
    void removeSong_atPosition2Of5_positionsStayContiguous_ac5() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int[] s = {song(), song(), song(), song(), song()};
        for (int i = 0; i < s.length; i++) addRow(p, s[i], i + 1);

        mvc.perform(as(me, delete("/api/library/playlists/" + p + "/songs/" + s[1])))
                .andExpect(status().isNoContent());
        assertThat(order(p)).containsExactly(s[0], s[2], s[3], s[4]);
        assertThat(positions(p)).containsExactly(1, 2, 3, 4);

        mvc.perform(as(me, delete("/api/library/playlists/" + p + "/songs/" + s[1])))
                .andExpect(status().isNotFound());
    }

    // ---- AC6 ---------------------------------------------------------------

    @Test
    void reorder_validSet_savesNewOrder_ac6() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int a = song(), b = song(), c = song();
        addRow(p, a, 1);
        addRow(p, b, 2);
        addRow(p, c, 3);
        mvc.perform(as(me, json(put("/api/library/playlists/" + p + "/order"),
                        "{\"songIds\":[" + c + "," + a + "," + b + "]}")))
                .andExpect(status().isNoContent());
        assertThat(order(p)).containsExactly(c, a, b);
        assertThat(positions(p)).containsExactly(1, 2, 3);
    }

    @Test
    void reorder_missingExtraOrDuplicate_returns400_orderUnchanged_ac6() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int a = song(), b = song(), c = song();
        addRow(p, a, 1);
        addRow(p, b, 2);
        addRow(p, c, 3);
        for (String body : List.of(
                "[" + b + "," + a + "]",                               // thiếu
                "[" + c + "," + b + "," + a + "," + song() + "]",      // thừa
                "[" + a + "," + a + "," + b + "," + c + "]",           // trùng
                "[" + a + "," + a + "," + b + "]")) {                  // trùng, đủ số lượng
            mvc.perform(as(me, json(put("/api/library/playlists/" + p + "/order"), "{\"songIds\":" + body + "}")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_PLAYLIST_ORDER"));
        }
        assertThat(order(p)).containsExactly(a, b, c);
    }

    // ---- AC7 / Rule 28 -----------------------------------------------------

    @Test
    void detail_hidesRemovedSongs_andReorderUsesVisibleSongsOnly_rule28_ac7() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int a = song(), hidden = song(), c = song();
        addRow(p, a, 1);
        addRow(p, hidden, 2);
        addRow(p, c, 3);
        removeSong(hidden);

        mvc.perform(as(me, get("/api/library/playlists/" + p)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songCount").value(2))
                .andExpect(jsonPath("$.songs", hasSize(2)))
                .andExpect(jsonPath("$.songs[0].song.id").value(a))
                .andExpect(jsonPath("$.songs[1].song.id").value(c))
                .andExpect(jsonPath("$.songs[1].position").value(2));
        mvc.perform(as(me, get("/api/library/playlists")))
                .andExpect(jsonPath("$[0].songCount").value(2));

        // Người dùng chỉ thấy 2 bài nên gửi 2 id; bài bị gỡ xuống cuối
        mvc.perform(as(me, json(put("/api/library/playlists/" + p + "/order"),
                        "{\"songIds\":[" + c + "," + a + "]}")))
                .andExpect(status().isNoContent());
        assertThat(order(p)).containsExactly(c, a, hidden);
    }

    // ---- AC8 ---------------------------------------------------------------

    @Test
    void publicPlaylistsOfUser_onlyPublic_ac8() throws Exception {
        int owner = user();
        int pub = playlist(owner, true);
        playlist(owner, false);
        mvc.perform(get("/api/library/users/" + owner + "/playlists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(pub));
    }

    // ---- AC9 ---------------------------------------------------------------

    @Test
    void delete_owner_removesPlaylist_ac9() throws Exception {
        int me = user();
        int p = playlist(me, false);
        addRow(p, song(), 1);
        mvc.perform(as(me, delete("/api/library/playlists/" + p))).andExpect(status().isNoContent());
        mvc.perform(as(me, get("/api/library/playlists"))).andExpect(jsonPath("$", hasSize(0)));
        assertThat(jdbc.queryForObject("select count(*) from playlist_song where playlist_id = ?", Integer.class, p))
                .isZero();
    }

    @Test
    void mine_coverIsFirstVisibleSong() throws Exception {
        int me = user();
        int p = playlist(me, false);
        int a = song();
        int b = song();
        addRow(p, a, 1);
        addRow(p, b, 2);
        String coverB = jdbc.queryForObject("select cover_url from song where song_id = ?", String.class, b);
        removeSong(a);
        mvc.perform(as(me, get("/api/library/playlists")))
                .andExpect(jsonPath("$[0].songCount").value(1))
                .andExpect(jsonPath("$[0].coverUrl").value(org.hamcrest.Matchers.containsString(coverB)));
    }
}
