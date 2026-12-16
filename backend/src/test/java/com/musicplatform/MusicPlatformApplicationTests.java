package com.musicplatform;

import com.musicplatform.catalog.api.CatalogQueryApi;
import com.musicplatform.security.CurrentUserProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class MusicPlatformApplicationTests {

    @MockitoBean
    private CatalogQueryApi catalogQueryApi;

    @MockitoBean
    private CurrentUserProvider currentUserProvider;

    @Test
    void contextLoads() {
    }
}