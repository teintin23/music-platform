package com.musicplatform.admin;

import com.musicplatform.catalog.api.CatalogModerationApi;
import com.musicplatform.catalog.api.dto.GenreDto;
import com.musicplatform.common.dto.PageResponse;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** S2-HA-03 · US-12 · Rules 5, 11, 28. CatalogModerationApi (Linh) được mock: chỉ kiểm lớp HTTP/quyền. */
@SpringBootTest
@AutoConfigureMockMvc
class AdminApiTest {

    private static final int ADMIN_ID = 1;
    private static final int LISTENER_ID = 4;

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @MockitoBean CatalogModerationApi moderation;

    private MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + jwt.issue(ADMIN_ID, "admin", "admin").token());
    }

    private MockHttpServletRequestBuilder asListener(MockHttpServletRequestBuilder req) {
        return req.header("Authorization", "Bearer " + jwt.issue(LISTENER_ID, "minh", "listener").token());
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String body) {
        return req.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    // ---- US-12-AC1: chỉ admin ---------------------------------------------

    @Test
    void everyEndpoint_listener_returns403_usAc1() throws Exception {
        List<MockHttpServletRequestBuilder> calls = List.of(
                get("/api/admin/catalog/songs"),
                get("/api/admin/catalog/albums"),
                get("/api/admin/catalog/artists"),
                json(patch("/api/admin/catalog/songs/1"), "{\"title\":\"x\"}"),
                json(patch("/api/admin/catalog/albums/1"), "{\"title\":\"x\"}"),
                json(patch("/api/admin/catalog/artists/1"), "{\"artistName\":\"x\"}"),
                post("/api/admin/catalog/songs/1/remove"),
                post("/api/admin/catalog/songs/1/restore"),
                post("/api/admin/catalog/albums/1/remove"),
                post("/api/admin/catalog/albums/1/restore"),
                post("/api/admin/catalog/artists/1/remove"),
                post("/api/admin/catalog/artists/1/restore"),
                get("/api/admin/genres"),
                json(post("/api/admin/genres"), "{\"name\":\"x\"}"),
                json(patch("/api/admin/genres/1"), "{\"name\":\"x\"}"),
                delete("/api/admin/genres/1"));
        for (MockHttpServletRequestBuilder call : calls) {
            mvc.perform(asListener(call))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));
        }
        verifyNoInteractions(moderation);
    }

    @Test
    void anonymous_returns401() throws Exception {
        mvc.perform(get("/api/admin/genres")).andExpect(status().isUnauthorized());
        verifyNoInteractions(moderation);
    }

    // ---- US-12-AC2: tìm kiếm + lọc removed ---------------------------------

    @Test
    void listSongs_passesQueryAndRemovedFilter_usAc2() throws Exception {
        when(moderation.listSongs(any(), any(), anyInt(), anyInt()))
                .thenReturn(new PageResponse<>(List.of(), 2, 10, 0, 0));
        mvc.perform(asAdmin(get("/api/admin/catalog/songs?q=love&removed=true&page=2&size=10")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(2));
        verify(moderation).listSongs("love", true, 2, 10);
    }

    @Test
    void listAlbums_withoutRemoved_meansAll_andClampsPaging_usAc2() throws Exception {
        when(moderation.listAlbums(any(), any(), anyInt(), anyInt()))
                .thenReturn(new PageResponse<>(List.of(), 0, 100, 0, 0));
        mvc.perform(asAdmin(get("/api/admin/catalog/albums?page=-3&size=5000")))
                .andExpect(status().isOk());
        verify(moderation).listAlbums(isNull(), isNull(), eq(0), eq(PageResponse.MAX_SIZE));
    }

    // ---- US-12-AC3: gỡ ghi removed_by = admin hiện tại (Rule 28) -------------

    @Test
    void remove_passesCurrentAdminId_rule28() throws Exception {
        mvc.perform(asAdmin(post("/api/admin/catalog/songs/7/remove"))).andExpect(status().isNoContent());
        mvc.perform(asAdmin(post("/api/admin/catalog/albums/8/remove"))).andExpect(status().isNoContent());
        mvc.perform(asAdmin(post("/api/admin/catalog/artists/9/remove"))).andExpect(status().isNoContent());
        verify(moderation).removeSong(7, ADMIN_ID);
        verify(moderation).removeAlbum(8, ADMIN_ID);
        verify(moderation).removeArtist(9, ADMIN_ID);
    }

    @Test
    void restore_callsCatalog_usAc4() throws Exception {
        mvc.perform(asAdmin(post("/api/admin/catalog/songs/7/restore"))).andExpect(status().isNoContent());
        verify(moderation).restoreSong(7);
    }

    @Test
    void remove_unknownId_returns404FromCatalog() throws Exception {
        doThrow(new ApiException(ErrorCode.NOT_FOUND)).when(moderation).removeSong(404, ADMIN_ID);
        mvc.perform(asAdmin(post("/api/admin/catalog/songs/404/remove")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    // ---- sửa ---------------------------------------------------------------

    @Test
    void updateSong_emptyGenres_returns400FromCatalog_rule5() throws Exception {
        doThrow(new ApiException(ErrorCode.GENRE_REQUIRED)).when(moderation).updateSong(5, null, List.of());
        mvc.perform(asAdmin(json(patch("/api/admin/catalog/songs/5"), "{\"genreIds\":[]}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("GENRE_REQUIRED"));
    }

    @Test
    void updateSong_passesTitleAndGenres() throws Exception {
        mvc.perform(asAdmin(json(patch("/api/admin/catalog/songs/5"), "{\"title\":\"New\",\"genreIds\":[1,2]}")))
                .andExpect(status().isNoContent());
        verify(moderation).updateSong(5, "New", List.of(1, 2));
    }

    @Test
    void updateArtist_blankName_returns400() throws Exception {
        mvc.perform(asAdmin(json(patch("/api/admin/catalog/artists/5"), "{\"artistName\":\"  \"}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        verifyNoInteractions(moderation);
    }

    // ---- genre (Rule 11) ---------------------------------------------------

    @Test
    void createGenre_returns201AndTrimsName() throws Exception {
        when(moderation.createGenre("Lo-fi")).thenReturn(new GenreDto(99, "Lo-fi"));
        mvc.perform(asAdmin(json(post("/api/admin/genres"), "{\"name\":\"  Lo-fi \"}")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(99));
    }

    @Test
    void createGenre_tooLong_returns400() throws Exception {
        mvc.perform(asAdmin(json(post("/api/admin/genres"), "{\"name\":\"" + "x".repeat(51) + "\"}")))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(moderation);
    }

    @Test
    void renameGenre_nameTaken_returns409_rule11_usAc7() throws Exception {
        when(moderation.renameGenre(3, "Pop")).thenThrow(new ApiException(ErrorCode.GENRE_NAME_TAKEN));
        mvc.perform(asAdmin(json(patch("/api/admin/genres/3"), "{\"name\":\"Pop\"}")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("GENRE_NAME_TAKEN"));
    }

    @Test
    void deleteGenre_inUse_returns409_rule11_usAc8() throws Exception {
        doThrow(new ApiException(ErrorCode.GENRE_IN_USE)).when(moderation).deleteGenre(1);
        mvc.perform(asAdmin(delete("/api/admin/genres/1")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("GENRE_IN_USE"));
    }

    @Test
    void deleteGenre_unused_returns204_usAc8() throws Exception {
        mvc.perform(asAdmin(delete("/api/admin/genres/2"))).andExpect(status().isNoContent());
        verify(moderation).deleteGenre(2);
    }
}
