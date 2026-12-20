package com.musicplatform.storage.service;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.storage.config.StorageProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.Http;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.MinioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * FileStorage trên RustFS / S3 (docs/api/storage.md). Tạo bucket khi backend khởi động.
 * MinioClient bọc lỗi mạng (vd connection refused) trong IllegalStateException, nên bắt cả hai loại.
 */
@Slf4j
@Service
@RequiredArgsConstructor
class S3FileStorage implements FileStorage, ApplicationRunner {

    private static final Map<String, String> EXTENSIONS = Map.of(
            "audio/mpeg", "mp3",
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp",
            "image/gif", "gif");

    private final MinioClient client;
    private final StorageProperties properties;

    private volatile boolean bucketReady;

    /** Storage chưa chạy thì backend vẫn lên được (trang không cần file vẫn dùng được); put() sẽ thử tạo lại. */
    @Override
    public void run(ApplicationArguments args) {
        try {
            ensureBucket();
        } catch (MinioException | IllegalStateException e) {
            log.warn("Object storage {} is not reachable yet: {}", properties.endpoint(), e.getMessage());
        }
    }

    @Override
    public String put(String keyPrefix, InputStream data, long size, String contentType) {
        String extension = EXTENSIONS.get(contentType);
        if (extension == null) {
            throw new IllegalArgumentException("Unsupported content type: " + contentType);
        }
        String key = keyPrefix + "/" + UUID.randomUUID() + "." + extension;
        try {
            ensureBucket();
            client.putObject(PutObjectArgs.builder()
                    .bucket(properties.bucket())
                    .object(key)
                    .stream(data, size, -1L)
                    .contentType(contentType)
                    .build());
            return key;
        } catch (MinioException | IllegalStateException e) {
            throw storageError("put " + key, e);
        }
    }

    @Override
    public String presignedGetUrl(String objectKey) {
        try {
            return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Http.Method.GET)
                    .bucket(properties.bucket())
                    .object(objectKey)
                    .expiry(1, TimeUnit.HOURS)
                    .build());
        } catch (MinioException | IllegalStateException e) {
            throw storageError("presign " + objectKey, e);
        }
    }

    @Override
    public void delete(String objectKey) {
        try {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.bucket())
                    .object(objectKey)
                    .build());
        } catch (MinioException | IllegalStateException e) {
            throw storageError("delete " + objectKey, e);
        }
    }

    private void ensureBucket() throws MinioException {
        if (bucketReady) {
            return;
        }
        String bucket = properties.bucket();
        if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            log.info("Created bucket {}", bucket);
        }
        bucketReady = true;
    }

    private static ApiException storageError(String action, Exception cause) {
        log.error("Object storage failed to {}", action, cause);
        return new ApiException(ErrorCode.STORAGE_ERROR);
    }
}
