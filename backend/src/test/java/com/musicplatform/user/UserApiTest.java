package com.musicplatform.user;

import com.jayway.jsonpath.JsonPath;
import com.musicplatform.catalog.api.CatalogQueryApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Chạy trên PostgreSQL của docker compose (cần seed 10_users.sql). Mỗi test rollback. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserApiTest {

    @Autowired MockMvc mvc;
    // Tạm: catalog chưa có bean CatalogQueryApi (S1-L-01) mà PlaybackService cần để dựng context.
    // Gỡ dòng này khi catalog của Linh vào main.
    @MockitoBean CatalogQueryApi catalogQueryApi;

    @Test
    void me_withoutToken_returns401Json() throws Exception {
        mvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void me_withInvalidToken_returns401() throws Exception {
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer not.a.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void me_returnsProfile() throws Exception {
        mvc.perform(get("/api/users/me").header("Authorization", bearer("minh")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.role").value("listener"))
                .andExpect(jsonPath("$.artistId").doesNotExist());
    }

    @Test
    void adminEndpoint_withListenerToken_returns403Json() throws Exception {
        mvc.perform(get("/api/admin/genres").header("Authorization", bearer("minh")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void update_usernameTakenByOther_returns409_rule2() throws Exception {
        mvc.perform(patch("/api/users/me").header("Authorization", bearer("minh"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"Tung\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USERNAME_TAKEN"));
    }

    @Test
    void update_changesUsernameAndEmail() throws Exception {
        mvc.perform(patch("/api/users/me").header("Authorization", bearer("minh"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"minh2\",\"email\":\"Minh2@Example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("minh2"))
                .andExpect(jsonPath("$.email").value("minh2@example.com"));
    }

    @Test
    void changePassword_wrongCurrent_returns401_thenCorrectWorks() throws Exception {
        String token = bearer("minh");
        mvc.perform(put("/api/users/me/password").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"nope\",\"newPassword\":\"newpassword123\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("BAD_CREDENTIALS"));

        mvc.perform(put("/api/users/me/password").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"password123\",\"newPassword\":\"newpassword123\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usernameOrEmail\":\"minh\",\"password\":\"newpassword123\"}"))
                .andExpect(status().isOk());
    }

    private String bearer(String username) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"usernameOrEmail\":\"%s\",\"password\":\"password123\"}".formatted(username)))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }
}
