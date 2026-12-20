package com.musicplatform.library;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** S2-HA-01 · US-08 · Rule 17. */
class LikeApiTest extends LibraryTestBase {

    private int likeRows(int userId, int songId) {
        return jdbc.queryForObject("select count(*) from liked_song where user_id = ? and song_id = ?",
                Integer.class, userId, songId);
    }

    @Test
    void like_newestFirst_andIdempotent_ac1_ac2() throws Exception {
        int me = user();
        int s1 = song();
        int s2 = song();
        mvc.perform(as(me, put("/api/library/liked/" + s1))).andExpect(status().isNoContent());
        jdbc.update("update liked_song set liked_time = now() - interval '1 hour' where user_id = ?", me);
        mvc.perform(as(me, put("/api/library/liked/" + s2))).andExpect(status().isNoContent());
        mvc.perform(as(me, put("/api/library/liked/" + s2))).andExpect(status().isNoContent());
        assertThat(likeRows(me, s2)).isEqualTo(1);

        mvc.perform(as(me, get("/api/library/liked")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.items[0].song.id").value(s2))
                .andExpect(jsonPath("$.items[1].song.id").value(s1));
    }

    @Test
    void unlike_removes_andIsIdempotent_ac3() throws Exception {
        int me = user();
        int s = song();
        mvc.perform(as(me, put("/api/library/liked/" + s))).andExpect(status().isNoContent());
        mvc.perform(as(me, delete("/api/library/liked/" + s))).andExpect(status().isNoContent());
        mvc.perform(as(me, delete("/api/library/liked/" + s))).andExpect(status().isNoContent());
        assertThat(likeRows(me, s)).isZero();
        mvc.perform(as(me, get("/api/library/liked"))).andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void likeAndUnlike_doNotTouchPlaylists_rule17_ac4() throws Exception {
        int me = user();
        int s = song();
        int p = playlist(me, false);
        addRow(p, s, 1);
        mvc.perform(as(me, put("/api/library/liked/" + s))).andExpect(status().isNoContent());
        mvc.perform(as(me, delete("/api/library/liked/" + s))).andExpect(status().isNoContent());
        assertThat(order(p)).containsExactly(s);
        assertThat(jdbc.queryForObject("select count(*) from playlist where user_id = ?", Integer.class, me))
                .isEqualTo(1);
    }

    @Test
    void likedIds_returnsOnlyLikedAmongGiven_ac5() throws Exception {
        int me = user();
        int a = song(), b = song(), c = song();
        mvc.perform(as(me, put("/api/library/liked/" + a)));
        mvc.perform(as(me, put("/api/library/liked/" + c)));
        mvc.perform(as(me, get("/api/library/liked/ids").param("songIds", a + "," + b + "," + c)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", containsInAnyOrder(a, c)));
        mvc.perform(as(me, get("/api/library/liked/ids"))).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void like_removedOrUnknownSong_returns404_andRemovedSongHiddenFromList_rule28() throws Exception {
        int me = user();
        int s = song();
        mvc.perform(as(me, put("/api/library/liked/" + s))).andExpect(status().isNoContent());
        removeSong(s);
        mvc.perform(as(me, get("/api/library/liked")))
                .andExpect(jsonPath("$.totalItems").value(0));
        mvc.perform(as(me, put("/api/library/liked/" + s))).andExpect(status().isNotFound());
        mvc.perform(as(me, put("/api/library/liked/999999999"))).andExpect(status().isNotFound());
    }

    @Test
    void liked_paging() throws Exception {
        int me = user();
        for (int i = 0; i < 3; i++) mvc.perform(as(me, put("/api/library/liked/" + song())));
        mvc.perform(as(me, get("/api/library/liked").param("page", "1").param("size", "2")))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void liked_anonymous_returns401() throws Exception {
        mvc.perform(get("/api/library/liked")).andExpect(status().isUnauthorized());
    }
}
