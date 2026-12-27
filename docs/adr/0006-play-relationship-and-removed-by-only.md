# ADR 0006 — Play là quan hệ M:N; kiểm duyệt chỉ ghi `removed_by`

- **Trạng thái:** Proposed
- **Ngày:** 26/12/2026 · **Người đề xuất:** Hoàng Anh · **Người duyệt:** Linh, Tuấn Anh
- **Liên quan:** Rule 12–14, Rule 28 · US-12-AC3, US-12-AC4 · thay một phần ADR [0005](0005-soft-delete-moderation.md) · `docs/ERD.drawio`

## Bối cảnh

Sau buổi chữa ERD, nhóm sửa lại EERD theo hai điểm:

1. Play không cần là thực thể. Không chức năng nào tìm một lượt nghe theo `play_id`: mọi truy vấn đều lọc theo listener, bài hoặc thời gian. Play là quan hệ **Plays** giữa Listener và Song, mang `started_time` và `second_listened`.
2. Các quan hệ RemovesArtist/Album/Song chỉ cần ghi **admin nào gỡ**. `removed_time` và thuộc tính suy ra `is_removed` bị bỏ khỏi EERD.

Schema, code và tài liệu phải khớp với EERD mới.

## Các phương án đã cân nhắc

| Phương án | Ưu | Nhược |
|---|---|---|
| Giữ `play_id` (khoá thay thế) | Khoá 8 byte; không đổi code | Không khớp EERD; không chặn được dòng trùng khi client gửi lại một lượt nghe |
| **Khoá `(user_id, song_id, started_time)`** | Đúng ánh xạ quan hệ M:N (hai khoá ngoại + `started_time`, vì một listener nghe lại một bài nhiều lần); gửi lại cùng lượt nghe không sinh dòng trùng | Khoá 16 byte; vẫn cần `idx_play_user` cho lịch sử theo thời gian |
| Giữ `removed_time` | Trả lời được "gỡ lúc nào" | Không khớp EERD đã chốt |
| **Chỉ `removed_by`** | Khớp EERD; một cột vừa là "ai gỡ" vừa là "đã gỡ chưa" (`IS NULL` = chưa gỡ) | Không còn biết thời điểm gỡ |

## Quyết định

- `play`: bỏ `play_id`, khoá chính `(user_id, song_id, started_time)`. Backend ghi bằng `INSERT … ON CONFLICT DO NOTHING`, nên client gửi lại đúng lượt nghe đó thì không ghi thêm. `RecordPlayResponse`, `PlayHistoryItem`, `RecentPlay` bỏ `playId`.
- `artist`, `album`, `song`: bỏ `removed_time` và `CHECK` đi kèm. Gỡ = set `removed_by`; khôi phục = set `removed_by = NULL`. Mọi truy vấn cho listener/artist lọc `removed_by IS NULL`. Trigger `*_removed_by_is_admin` giữ nguyên.
- Admin row DTO (`AdminSongRow`, `AdminAlbumRow`, `AdminArtistRow`) bỏ `removedTime`.
- Các quyết định khác của ADR 0005 (soft delete, quy tắc ẩn theo album/main artist, chỉ `/api/admin/**` thấy item đã gỡ) giữ nguyên.

## Hệ quả

- Tốt: schema đúng với EERD; ghi lượt nghe lặp lại do mạng không làm sai số stream.
- Phải chấp nhận: không còn thời điểm gỡ trong DB và trên trang admin; Rule 28 đổi thành "ghi admin nào gỡ".
- Việc phát sinh: mỗi máy dev phải reset DB (`docker compose down -v && docker compose up -d`); file proposal PDF cần cập nhật bản sau.
