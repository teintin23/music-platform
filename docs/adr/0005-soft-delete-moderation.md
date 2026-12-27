# ADR 0005 — Kiểm duyệt bằng soft delete (`removed_by`, `removed_time`)

- **Trạng thái:** Accepted (Sprint 0, 13/12/2026; ghi thành văn bản 16/12/2026) · phần `removed_time` Superseded by [0006](0006-play-relationship-and-removed-by-only.md)
- **Liên quan:** FR-MOD-03, 04 · NFR-DAT-03 · Rule 28 · task S2-L-04, S2-HA-03 · `docs/api/admin.md`

## Bối cảnh

Rule 28: khi admin gỡ song, album hoặc artist, hệ thống ghi admin nào gỡ và lúc nào; item bị ẩn với listener. Bài bị gỡ đã có play, nằm trong playlist, liked songs và chart cũ — xoá cứng sẽ làm mất lịch sử và thống kê.

## Các phương án đã cân nhắc

| Phương án | Ưu | Nhược |
|---|---|---|
| Xoá cứng + bảng log | Query listener đơn giản | Mất play, chart, playlist liên quan; không khôi phục được |
| Cờ `is_removed` + bảng log riêng | Query đơn giản | Hai nơi phải luôn khớp nhau |
| **Hai cột `removed_by`, `removed_time` trên `artist`, `album`, `song`** | Đúng EERD (RemovesArtist/Album/Song, `is_removed` là thuộc tính suy ra); một nguồn; khôi phục được | Mọi query cho listener phải nhớ lọc |

## Quyết định

- Gỡ = set `removed_by` (admin hiện tại) và `removed_time = now()`; khôi phục = set cả hai về `NULL`. DB bảo đảm hai cột cùng null hoặc cùng có giá trị (`CHECK`) và `removed_by` phải là admin (trigger `*_removed_by_is_admin`).
- Gỡ album hoặc artist **không** gỡ từng bài. Catalog lọc: bài bị ẩn nếu chính nó, album của nó, hoặc main artist của nó đã bị gỡ.
- Mọi API listener/artist lọc `removed_time IS NULL` theo quy tắc trên và trả 404 khi truy cập trực tiếp item đã gỡ. Chỉ `/api/admin/**` thấy item đã gỡ.
- Lịch sử play giữ nguyên. Chart mới không tính bài đã gỡ (ADR [0004](0004-daily-chart-snapshots.md)).

## Hệ quả

- Tốt: khôi phục được; giữ nguyên lịch sử và thống kê; trả lời được câu hỏi "ai gỡ, lúc nào".
- Phải chấp nhận: mỗi query công khai phải lọc đúng ba điều kiện — dễ quên. Giảm rủi ro bằng cách gom điều kiện lọc vào một chỗ trong catalog và test US-05-AC2, US-12-AC3, US-12-AC5.
- Việc phát sinh: library (playlist, liked) và search cũng phải bỏ bài đã gỡ khi trả về.
