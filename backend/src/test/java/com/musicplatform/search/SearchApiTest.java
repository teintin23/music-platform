package com.musicplatform.search;

import com.musicplatform.catalog.CatalogTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SearchApiTest extends CatalogTestBase {

    @Test
    @DisplayName("US-11-AC1 không phân biệt hoa thường, trả 3 nhóm, tên bắt đầu bằng từ khoá xếp trước")
    void search_isCaseInsensitiveAndGrouped() throws Exception {
        int artist = artist("The Zyx Bus");
        int g = genre("T-Genre");
        int inside = song("A Zyx Bus", artist, g, null);
        int prefix = song("Zyx Bus", artist, g, null);
        int album = album(artist, "ZYX BUS (Deluxe)");

        mvc.perform(get("/api/search").param("q", " zyx bus "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.songs[*].id", contains(prefix, inside)))
                .andExpect(jsonPath("$.artists[*].id", contains(artist)))
                .andExpect(jsonPath("$.albums[*].id", contains(album)));
    }

    @Test
    @DisplayName("US-11-AC2 q rỗng, thiếu hoặc dài hơn 100 ký tự trả VALIDATION_FAILED")
    void search_invalidQuery_returns400() throws Exception {
        for (String url : new String[]{"/api/search", "/api/search?q=", "/api/search?q=%20", "/api/search?q=" + "a".repeat(101)}) {
            mvc.perform(get(java.net.URI.create(url)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        }
        mvc.perform(get("/api/search").param("q", "a".repeat(100))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("US-11-AC3 mặc định 10 kết quả mỗi nhóm, limit quá 50 tự giới hạn về 50")
    void search_limitsEachGroup() throws Exception {
        int artist = artist("A");
        int g = genre("T-Genre");
        for (int i = 0; i < 51; i++) {
            song("Zyx " + i, artist, g, null);
        }
        mvc.perform(get("/api/search?q=zyx")).andExpect(jsonPath("$.songs", hasSize(10)));
        mvc.perform(get("/api/search?q=zyx&limit=50")).andExpect(jsonPath("$.songs", hasSize(50)));
        mvc.perform(get("/api/search?q=zyx&limit=1000")).andExpect(jsonPath("$.songs", hasSize(50)));
    }

    @Test
    @DisplayName("US-11-AC4 item đã gỡ không xuất hiện (Rule 28)")
    void search_skipsRemovedItems_rule28() throws Exception {
        int g = genre("T-Genre");
        int artist = artist("A");
        int gone = artist("Zyx gone");
        remove("song", song("Zyx song", artist, g, null));
        remove("album", album(artist, "Zyx album"));
        album(gone, "Zyx album of gone");
        song("Zyx song of gone", gone, g, null);
        remove("artist", gone);

        mvc.perform(get("/api/search?q=zyx"))
                .andExpect(jsonPath("$.songs", hasSize(0)))
                .andExpect(jsonPath("$.artists", hasSize(0)))
                .andExpect(jsonPath("$.albums", hasSize(0)));
    }

    @Test
    @DisplayName("Ký tự % và _ trong từ khoá chỉ là chữ thường")
    void search_escapesWildcards() throws Exception {
        int artist = artist("A");
        int g = genre("T-Genre");
        int literal = song("100%_zyx!", artist, g, null);
        song("100 a zyx!", artist, g, null);
        mvc.perform(get("/api/search").param("q", "100%_zyx!"))
                .andExpect(jsonPath("$.songs[*].id", contains(literal)));
    }
}
