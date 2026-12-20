# ADR 0002 — Schema do `init.sql` quản lý, rule cấu trúc chặn bằng constraint và trigger

- **Trạng thái:** Accepted (Sprint 0, 13/12/2026; ghi thành văn bản 16/12/2026)
- **Liên quan:** NFR-DAT-01, NFR-DAT-02 · Rule 1, 2, 4, 5, 8, 9, 11, 16, 28 · `database/init.sql`

## Bối cảnh

28 rule của Proposal phải đúng trong mọi trường hợp, kể cả khi dữ liệu được ghi bởi seed SQL (177 bài, ≈ 20.000 play), bởi SQL viết tay khi debug, hay bởi 3 module do 3 người (và 3 AI agent) viết song song. Nếu rule chỉ nằm trong code Java, một module viết sót là dữ liệu sai lọt vào và chart/thống kê sai theo.

## Các phương án đã cân nhắc

| Phương án | Ưu | Nhược |
|---|---|---|
| Hibernate `ddl-auto: update`, rule chỉ trong service | Nhanh lúc đầu | Schema trôi theo entity của từng người; seed SQL bỏ qua được rule |
| Flyway/Liquibase migration | Chuẩn cho sản phẩm thật | Thêm dependency; dự án 1 tuần, schema chốt từ Proposal, reset DB là chấp nhận được |
| **Một file `init.sql`, Hibernate `validate`, rule cấu trúc bằng constraint/trigger** | Một nguồn schema, DB chặn mọi đường ghi | Đổi schema phải reset DB; logic nằm ở hai nơi (DB + service) |

## Quyết định

- `database/init.sql` là nguồn duy nhất của schema; `spring.jpa.hibernate.ddl-auto: validate`. Docker Compose chạy `init.sql` rồi `seed.sql` khi tạo volume.
- Rule cấu trúc được DB chặn:
  - Unique: username, email (Rule 2), tên genre (Rule 11); khoá chính `playlist_song(playlist_id, song_id)` (Rule 16); `artist.artist_id` vừa là PK vừa là FK tới `app_user` (Rule 4).
  - Trigger: `artist_owner_is_listener`, `app_user_admin_has_no_artist` (Rule 1); `*_removed_by_is_admin` + `CHECK ((removed_by IS NULL) = (removed_time IS NULL))` (Rule 28); `play_within_duration`; `chart_*_type`.
  - Trigger deferred (`DEFERRABLE INITIALLY DEFERRED`) kiểm lúc commit: mỗi bài có ≥ 1 genre và đúng 1 main artist (Rule 5, 8, 9) — cho phép insert `song`, `song_artist`, `song_genre` trong cùng transaction.
  - `ON DELETE RESTRICT` từ `song_genre` tới `genre` (Rule 11).
- Service vẫn kiểm tra trước và ném `ApiException(ErrorCode.X)` để client nhận mã lỗi rõ ràng (409, 400) thay vì 500 từ lỗi DB.

## Hệ quả

- Tốt: seed và mọi module đều bị chặn như nhau; schema khớp đúng Proposal §6; agent không thể "tự tạo bảng".
- Phải chấp nhận: đổi schema = PR `shared:` review đủ 3 người + mọi người chạy `docker compose down -v && docker compose up -d` (mất dữ liệu local).
- Việc phát sinh: test cho rule phải kiểm cả đường service (mã lỗi đúng) chứ không chỉ dựa vào trigger.
