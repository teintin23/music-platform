package com.musicplatform.catalog.service;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.storage.service.FileStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

/** Kiểm tra và đưa file người dùng gửi lên storage. */
@Slf4j
@Component
@RequiredArgsConstructor
class MediaUploader {

    static final long MB = 1024 * 1024;
    static final long MAX_AUDIO_BYTES = 10 * MB;
    static final long MAX_COVER_BYTES = 10 * MB;
    static final long MAX_AVATAR_BYTES = 2 * MB;

    private static final String MP3 = "audio/mpeg";
    /** Không nhận SVG: file SVG chứa được script. */
    private static final Set<String> IMAGES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final FileStorage storage;

    void checkAudio(MultipartFile file) {
        if (isAbsent(file) || !MP3.equals(file.getContentType())) {
            throw new ApiException(ErrorCode.INVALID_AUDIO);
        }
        if (file.getSize() > MAX_AUDIO_BYTES) {
            throw new ApiException(ErrorCode.INVALID_AUDIO, "MP3 file must not exceed 10 MB");
        }
        if (!looksLikeMp3(file)) {
            throw new ApiException(ErrorCode.INVALID_AUDIO, "File content is not MP3");
        }
    }

    /** Ảnh là tuỳ chọn: không gửi thì bỏ qua. */
    void checkImage(MultipartFile file, long maxBytes, String field) {
        if (isAbsent(file)) {
            return;
        }
        if (file.getContentType() == null || !IMAGES.contains(file.getContentType())) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, field + ": must be a JPEG, PNG, WebP or GIF image");
        }
        if (file.getSize() > maxBytes) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, field + ": must not exceed " + maxBytes / MB + " MB");
        }
    }

    /** Trả object key, hoặc null nếu không có file. Gọi check… trước. */
    String store(String keyPrefix, MultipartFile file) {
        if (isAbsent(file)) {
            return null;
        }
        try (InputStream in = file.getInputStream()) {
            return storage.put(keyPrefix, in, file.getSize(), file.getContentType());
        } catch (IOException e) {
            log.error("Cannot read the uploaded file", e);
            throw new ApiException(ErrorCode.STORAGE_ERROR);
        }
    }

    /** Dọn file không còn dùng. Lỗi ở đây chỉ để lại một object thừa, không được che lỗi gốc của request. */
    void discard(String key) {
        if (key == null || isExternalUrl(key)) {
            return;
        }
        try {
            storage.delete(key);
        } catch (RuntimeException e) {
            log.warn("Orphan object left in storage: {}", key, e);
        }
    }

    /** Dữ liệu demo lưu thẳng URL ảnh của Deezer thay vì object key. */
    static boolean isExternalUrl(String key) {
        return key.startsWith("http://") || key.startsWith("https://");
    }

    /** Content-Type do client tự khai, nên xem thêm vài byte đầu: thẻ ID3 hoặc frame sync của MPEG Layer III. */
    private static boolean looksLikeMp3(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] head = in.readNBytes(3);
            return head.length == 3
                    && (head[0] == 'I' && head[1] == 'D' && head[2] == '3'
                    || (head[0] & 0xFF) == 0xFF && (head[1] & 0xE6) == 0xE2);
        } catch (IOException e) {
            log.error("Cannot read the uploaded file", e);
            throw new ApiException(ErrorCode.STORAGE_ERROR);
        }
    }

    private static boolean isAbsent(MultipartFile file) {
        return file == null || file.isEmpty();
    }
}
