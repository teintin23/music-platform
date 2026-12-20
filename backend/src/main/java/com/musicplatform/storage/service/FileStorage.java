package com.musicplatform.storage.service;

import java.io.InputStream;

/** Lưu file nhạc và ảnh. Chỉ module catalog gọi. Owner: [Linh]. Contract: docs/api/storage.md. */
public interface FileStorage {

    /** Trả object key "{keyPrefix}/{uuid}.{ext}", vd "songs/2f1c….mp3"; ext suy từ contentType. */
    String put(String keyPrefix, InputStream data, long size, String contentType);

    /** URL GET mở được ngay, hạn 1 giờ. */
    String presignedGetUrl(String objectKey);

    void delete(String objectKey);
}
