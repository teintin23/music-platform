package com.musicplatform.storage.service;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.storage.config.StorageProperties;
import io.minio.MinioClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Chạy với service storage của docker compose. */
@SpringBootTest
class S3FileStorageTest {

    private static final byte[] CONTENT = "fake mp3".getBytes(StandardCharsets.UTF_8);

    @Autowired FileStorage storage;

    @Test
    @DisplayName("S1-L-03 put trả key songs/<uuid>.mp3, presigned URL tải được file (kể cả Range để tua), delete xoá file")
    void putPresignDelete_roundTrip() throws Exception {
        String key = storage.put("songs", new ByteArrayInputStream(CONTENT), CONTENT.length, "audio/mpeg");
        assertThat(key).matches("songs/[0-9a-f-]{36}\\.mp3");

        String url = storage.presignedGetUrl(key);
        assertThat(url).contains("X-Amz-Expires=3600");
        HttpResponse<byte[]> full = fetch(url, null);
        assertThat(full.statusCode()).isEqualTo(200);
        assertThat(full.body()).isEqualTo(CONTENT);
        assertThat(full.headers().firstValue("Content-Type")).hasValue("audio/mpeg");
        assertThat(fetch(url, "bytes=0-3").statusCode()).isEqualTo(206);

        storage.delete(key);
        assertThat(fetch(url, null).statusCode()).isEqualTo(404);
    }

    @Test
    @DisplayName("S1-L-03 không kết nối được storage thì ném STORAGE_ERROR, nhưng backend vẫn khởi động")
    void storageDown_throwsStorageError() {
        StorageProperties props = new StorageProperties("http://127.0.0.1:1", "a", "b-secret-key", "music");
        S3FileStorage down = new S3FileStorage(MinioClient.builder().endpoint(props.endpoint())
                .credentials(props.accessKey(), props.secretKey()).region("us-east-1").build(), props);
        down.run(null);
        assertThatThrownBy(() -> down.put("songs", new ByteArrayInputStream(CONTENT), CONTENT.length, "audio/mpeg"))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.code()).isEqualTo(ErrorCode.STORAGE_ERROR));
    }

    private static HttpResponse<byte[]> fetch(String url, String range) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url));
        if (range != null) {
            request.header("Range", range);
        }
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofByteArray());
    }
}
