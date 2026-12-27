package com.musicplatform.catalog;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Đếm stream qua PlaybackQueryApi thật (StudioApiTest mock API này nên không bắt được lỗi ở truy vấn). */
class StudioStreamCountTest extends CatalogTestBase {

    @Test
    @DisplayName("US-13-AC5 3 play >= 15 s và 2 play < 15 s thì streamCount = 3; bài featured cũng được đếm (Rule 13)")
    void mySongs_countOnlyStreams() throws Exception {
        int me = artist("Me");
        int other = artist("Other");
        int genre = genre("T-Stream");
        int mine = song("Mine", me, genre, null);
        int guest = song("Guest", other, genre, null, me);
        int unplayed = song("Unplayed", me, genre, null);
        play(mine, 15, 20, 30, 14, 1);
        play(guest, 15, 14);

        mvc.perform(get("/api/studio/songs").with(as(me)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", contains(unplayed, guest, mine)))
                .andExpect(jsonPath("$[*].streamCount", contains(0, 1, 3)));
    }

    /** Mỗi số giây là một lượt nghe riêng, cách nhau 1 phút (khoá của play gồm started_time). */
    private void play(int songId, int... seconds) {
        int listener = listener();
        for (int i = 0; i < seconds.length; i++) {
            jdbc.update("insert into play (user_id, song_id, started_time, second_listened) "
                    + "values (?, ?, timestamp '2026-12-14 10:00:00' + ? * interval '1 minute', ?)",
                    listener, songId, i, seconds[i]);
        }
    }
}
