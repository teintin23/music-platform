package com.musicplatform.common;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.common.exception.GlobalExceptionHandler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.apache.tomcat.util.http.fileupload.impl.FileSizeLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new TestController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void apiException_usesStatusAndCodeOfErrorCode() throws Exception {
        mvc.perform(get("/test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("USERNAME_TAKEN"))
                .andExpect(jsonPath("$.message").value("Username is already taken"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void invalidBody_returns400WithFieldName() throws Exception {
        mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("name")));
    }

    @Test
    void malformedJson_returns400() throws Exception {
        mvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void unexpectedException_returns500WithoutLeakingDetails() throws Exception {
        mvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message").value("Unexpected server error"));
    }

    @Test
    @DisplayName("US-04-AC3 file nhạc vượt giới hạn multipart trả INVALID_AUDIO")
    void audioTooLarge_returnsInvalidAudio() throws Exception {
        mvc.perform(post("/api/studio/songs").param("field", "file"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_AUDIO"));
        // cả request vượt giới hạn: không biết field nào
        mvc.perform(post("/api/studio/songs"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_AUDIO"));
    }

    @Test
    void imageTooLarge_returnsValidationFailed() throws Exception {
        mvc.perform(post("/api/studio/songs").param("field", "cover"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mvc.perform(post("/api/studio/albums").param("field", "cover"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    record Body(@NotBlank String name) {
    }

    @RestController
    static class TestController {
        @GetMapping("/test/conflict")
        void conflict() {
            throw new ApiException(ErrorCode.USERNAME_TAKEN);
        }

        @PostMapping("/test/body")
        void body(@Valid @RequestBody Body body) {
        }

        @PostMapping({"/api/studio/songs", "/api/studio/albums"})
        void upload(@RequestParam(required = false) String field) {
            if (field == null) throw new MaxUploadSizeExceededException(-1);
            var cause = new FileSizeLimitExceededException("too large", 11, 10);
            cause.setFieldName(field);
            throw new MaxUploadSizeExceededException(-1, new IllegalStateException(cause));
        }

        @GetMapping("/test/boom")
        void boom() {
            throw new IllegalStateException("secret internal detail");
        }
    }
}
