package com.musicplatform.library;

import com.musicplatform.library.api.FollowQueryApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** S2-HA-01 · US-09 · Rule 18. */
class FollowApiTest extends LibraryTestBase {

    @Autowired FollowQueryApi followQuery;

    @Test
    void follow_countIncreases_andRepeatIsIdempotent_ac1_ac2() throws Exception {
        int me = user();
        int other = user();
        int a = artist();
        mvc.perform(as(other, put("/api/library/following/" + a))).andExpect(status().isOk());
        mvc.perform(as(me, put("/api/library/following/" + a)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.following").value(true))
                .andExpect(jsonPath("$.followerCount").value(2));
        mvc.perform(as(me, put("/api/library/following/" + a)))
                .andExpect(jsonPath("$.followerCount").value(2));
    }

    @Test
    void unfollow_deletesRow_countDecreases_rule18_ac3() throws Exception {
        int me = user();
        int a = artist();
        mvc.perform(as(me, put("/api/library/following/" + a)));
        mvc.perform(as(me, delete("/api/library/following/" + a)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.following").value(false))
                .andExpect(jsonPath("$.followerCount").value(0));
        assertThat(jdbc.queryForObject("select count(*) from follow where user_id = ? and artist_id = ?",
                Integer.class, me, a)).isZero();
        mvc.perform(as(me, delete("/api/library/following/" + a))).andExpect(status().isOk());
    }

    @Test
    void state_anonymous_followingFalseWithCount_ac4() throws Exception {
        int fan = user();
        int a = artist();
        mvc.perform(as(fan, put("/api/library/following/" + a)));
        mvc.perform(get("/api/library/following/" + a))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.following").value(false))
                .andExpect(jsonPath("$.followerCount").value(1));
        mvc.perform(as(fan, get("/api/library/following/" + a)))
                .andExpect(jsonPath("$.following").value(true));
    }

    @Test
    void followingList_hasArtistsAndTime_newestFirst_hidesRemoved_ac5() throws Exception {
        int me = user();
        int a1 = artist();
        int a2 = artist();
        int gone = artist();
        mvc.perform(as(me, put("/api/library/following/" + a1)));
        jdbc.update("update follow set followed_time = now() - interval '1 day' where user_id = ?", me);
        mvc.perform(as(me, put("/api/library/following/" + a2)));
        mvc.perform(as(me, put("/api/library/following/" + gone)));
        removeArtist(gone);
        mvc.perform(as(me, get("/api/library/following")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].artist.id").value(a2))
                .andExpect(jsonPath("$[1].artist.id").value(a1))
                .andExpect(jsonPath("$[1].followedTime").exists());
    }

    @Test
    void follow_unknownOrRemovedArtist_returns404_ac6() throws Exception {
        int me = user();
        int a = artist();
        removeArtist(a);
        mvc.perform(as(me, put("/api/library/following/" + a))).andExpect(status().isNotFound());
        mvc.perform(as(me, put("/api/library/following/999999999"))).andExpect(status().isNotFound());
        mvc.perform(get("/api/library/following/999999999")).andExpect(status().isNotFound());
        int plainUser = user();
        mvc.perform(as(me, put("/api/library/following/" + plainUser))).andExpect(status().isNotFound());
    }

    @Test
    void follow_anonymous_returns401() throws Exception {
        mvc.perform(put("/api/library/following/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/library/following")).andExpect(status().isUnauthorized());
    }

    @Test
    void followQueryApi_countsAndChecks() throws Exception {
        int me = user();
        int a = artist();
        assertThat(followQuery.countFollowers(a)).isZero();
        mvc.perform(as(me, put("/api/library/following/" + a)));
        assertThat(followQuery.countFollowers(a)).isEqualTo(1);
        assertThat(followQuery.isFollowing(me, a)).isTrue();
        assertThat(followQuery.isFollowing(user(), a)).isFalse();
    }
}
