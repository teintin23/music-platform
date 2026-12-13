# Storage (nội bộ, không có REST endpoint)

Owner: **[Linh]** · package `com.musicplatform.storage`

- Server: RustFS (S3-compatible, thay MinIO) — `docker-compose.yml` service `storage`, endpoint `app.storage.endpoint`.
- Client: `io.minio:minio` (`MinioClient`), bucket `app.storage.bucket` (mặc định `music`), tạo nếu chưa có khi khởi động.

```java
public interface FileStorage {
    String put(String keyPrefix, InputStream data, long size, String contentType); // trả object key, vd "songs/2f1c...mp3"
    String presignedGetUrl(String objectKey);                                       // hạn 1 giờ
    void delete(String objectKey);
}
```

Chỉ module `catalog` gọi `FileStorage`. Module khác cần URL thì đã có sẵn trong `SongSummary.audioUrl/coverUrl`.
Dữ liệu demo (177 bài Deezer 30s) được nạp bằng `docker compose --profile seed run --rm seed-media` (task S3-HA-01).
