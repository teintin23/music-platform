# Muzique — Đặc tả yêu cầu phần mềm (SRS)

> **[SHARED]** · Phiên bản **1.0** · 16/12/2026 · Nhóm 5 (171193)
> Cấu trúc theo ISO/IEC/IEEE 29148:2018 (rút gọn cho đồ án). Đặc tả gốc: [`Project Proposal - Group 5.pdf`](../Project%20Proposal%20-%20Group%205.pdf).
> **Nguồn duy nhất** của yêu cầu chức năng (FR) và phi chức năng (NFR). Luật nghiệp vụ nằm ở [`business-rules.md`](business-rules.md), kịch bản và tiêu chí chấp nhận ở [`user-stories.md`](user-stories.md), API ở [`../api/`](../api/README.md).

| | |
|---|---|
| Thành viên | Hoàng Anh (202417093) · Đào Tuấn Anh (202417098) · Hoàng Mạnh Linh (202517022) |
| Công nghệ | Next.js 16 · Spring Boot 4.2 (Java 21) · PostgreSQL 17 · RustFS (S3) |
| Thời gian | 13/12 – 20/12/2026 (Sprint 0 → Sprint 3 + buffer, xem [sprint-plan](../sprints/sprint-plan.md)) |

## 1. Giới thiệu

### 1.1 Mục đích

Tài liệu mô tả Muzique phải làm gì (FR) và phải đạt chất lượng nào (NFR), để 3 thành viên và các AI agent code song song theo cùng một nguồn, và để kiểm thử/nghiệm thu có căn cứ.

### 1.2 Phạm vi

Muzique là web nghe nhạc với ba vai trò:

| Vai trò | Làm được gì |
|---|---|
| **Listener** | Tìm, duyệt, nghe nhạc; playlist, liked songs, follow artist; xem chart và thống kê của mình |
| **Artist** (listener có artist profile) | Mọi quyền của listener + workspace: đăng bài 15–30 giây, quản lý album, xem analytics của mình |
| **Admin** | Kiểm duyệt catalogue (sửa/gỡ/khôi phục song, album, artist), quản lý genre, xem dashboard toàn nền tảng |

**Trong phạm vi:** một web app (Next.js) + một REST API (Spring Boot) + PostgreSQL + object storage S3; chạy local bằng Docker Compose; dữ liệu demo 177 bài 30 giây từ Deezer.

**Ngoài phạm vi:** app mobile native; trả phí, quảng cáo, bản quyền; bài dài hơn 30 giây; gợi ý bằng ML; mạng xã hội (comment, chia sẻ); email/khôi phục mật khẩu; deploy production.

### 1.3 Thuật ngữ

| Thuật ngữ | Nghĩa |
|---|---|
| Play | Một lần nghe một bài, tạo ra mỗi khi **dừng phát** (hết bài, chọn bài khác, skip, đóng app). Pause không phải dừng (Rule 12) |
| Stream | Play có `second_listened >= 15` (Rule 13). Chỉ stream được tính vào chart và thống kê |
| Single | Bài không thuộc album nào (Rule 6) |
| Main / featured artist | Mỗi bài có đúng 1 main artist (người upload), các artist khác là featured (Rule 9) |
| Gỡ (remove) | Soft delete: ghi `removed_by` + `removed_time`; item bị ẩn với listener (Rule 28) |
| Chart | Top 10 song / artist / listener theo kỳ `last_7_days`, `current_month`, `all_time`, hệ thống tạo lúc 00:00 (Rule 21) |
| Monthly listeners | Số listener khác nhau có ≥ 1 stream bài của artist trong 30 ngày gần nhất (Rule 25) |
| Contract | Đặc tả API trong `docs/api/`; code phải khớp 100% |

### 1.4 Tài liệu tham chiếu

- ISO/IEC/IEEE 29148:2018 — Requirements engineering
- [`Project Proposal - Group 5.pdf`](../Project%20Proposal%20-%20Group%205.pdf) §2 (mô tả nghiệp vụ), §3 (28 rule), §5 (EERD), §6 (schema)
- [`database/init.sql`](../../database/init.sql) — schema và trigger thực thi
- [`docs/api/README.md`](../api/README.md) — quy ước HTTP, kiểu dùng chung, mã lỗi

## 2. Mô tả tổng quan

### 2.1 Bối cảnh hệ thống

```mermaid
flowchart LR
  U[Trình duyệt<br/>Listener · Artist · Admin] -->|HTTPS + JWT| FE[Frontend<br/>Next.js 16 :3000]
  FE -->|REST /api| BE[Backend<br/>Spring Boot :8080]
  U -->|presigned URL<br/>tải mp3, ảnh| S3[(RustFS S3<br/>bucket music)]
  BE --> DB[(PostgreSQL 17)]
  BE -->|put / presign| S3
  CRON[ChartScheduler<br/>00:00 Asia/Ho_Chi_Minh] --> BE
```

Backend là modular monolith (ADR [0001](../adr/0001-monorepo-vertical-ownership.md)): mỗi module sở hữu bảng của mình, gọi nhau qua package `api/`.

### 2.2 Tác nhân (actor)

| Actor | Mô tả |
|---|---|
| Khách (chưa đăng nhập) | Xem catalogue, tìm kiếm, chart, playlist public. Không phát nhạc được |
| Listener | Tài khoản `role = listener` |
| Artist | Listener có dòng trong bảng `artist` (`artist_id = user_id`). Không nằm trong JWT, kiểm tra qua `CatalogQueryApi.isArtist` |
| Admin | Tài khoản `role = admin`. Không thể có artist profile (Rule 1) |
| Hệ thống (scheduler) | Tạo chart mỗi ngày lúc 00:00 (Rule 21) |

### 2.3 Môi trường vận hành

- Trình duyệt desktop/mobile hiện đại (Chrome, Edge, Firefox, Safari bản mới nhất), màn hình rộng ≥ 375 px.
- Máy dev: Docker Desktop, JDK 21+, Node.js 22+. Cổng: web 3000, API 8080, Postgres 5433, pgAdmin 5050, S3 9000/9001.
- Múi giờ nghiệp vụ: `Asia/Ho_Chi_Minh`.

### 2.4 Ràng buộc thiết kế

- Schema chỉ ở `database/init.sql`, Hibernate `validate` (ADR [0002](../adr/0002-business-rules-in-database.md)).
- Không thêm dependency, không đổi cấu hình khi chưa có PR `shared:` (AGENTS.md §2).
- Giao diện theo [design system Muzique](../conventions/design-system.md): nền tối, token màu, `lucide-react`.
- Phải xong và demo được trước 20/12/2026.

### 2.5 Giả định và phụ thuộc

- File nhạc demo là preview 30 giây hợp lệ của Deezer, chỉ dùng cho mục đích học tập; không commit `.mp3` vào repo.
- Một máy chạy được toàn bộ hệ thống; không yêu cầu nhiều instance backend (scheduler chạy trong cùng process).

## 3. Use case

### 3.1 Danh sách

| ID | Use case | Actor chính | User story |
|---|---|---|---|
| UC-01 | Đăng ký, đăng nhập, đăng xuất | Khách, mọi user | US-01 |
| UC-02 | Quản lý tài khoản | Listener, Artist, Admin | US-02 |
| UC-03 | Trở thành artist | Listener | US-03 |
| UC-04 | Upload bài hát | Artist | US-04 |
| UC-05 | Khám phá: bài mới, genre, artist, album | Khách, Listener | US-05, US-10 |
| UC-06 | Tìm kiếm | Khách, Listener | US-11 |
| UC-07 | Phát nhạc và ghi lượt nghe | Listener | US-06 |
| UC-08 | Quản lý playlist | Listener | US-07 |
| UC-09 | Like bài hát | Listener | US-08 |
| UC-10 | Follow artist | Listener | US-09 |
| UC-11 | Quản lý bài và album của mình | Artist | US-13 |
| UC-12 | Kiểm duyệt catalogue, quản lý genre | Admin | US-12 |
| UC-13 | Tạo chart hằng ngày | Hệ thống | US-14 |
| UC-14 | Xem chart | Mọi người | US-14 |
| UC-15 | Xem thống kê cá nhân | Listener | US-15 |
| UC-16 | Xem artist analytics | Artist | US-16 |
| UC-17 | Xem dashboard nền tảng | Admin | US-17 |

### 3.2 Use case chi tiết (các luồng có rủi ro nghiệp vụ cao)

#### UC-04 Upload bài hát

- **Tiền điều kiện:** đã đăng nhập, đã có artist profile.
- **Luồng chính:** (1) Artist mở `/studio/songs`, chọn file MP3. (2) FE đo thời lượng, kiểm tra 15–30 s. (3) Artist nhập tên, chọn ≥ 1 genre, tuỳ chọn album của mình và featured artist. (4) FE gửi multipart `POST /api/studio/songs`. (5) BE lưu file lên S3 → insert `song`, `song_artist` (người upload là `main`), `song_genre` trong 1 transaction → commit, trigger deferred kiểm Rule 5, 8, 9. (6) Bài xuất hiện đầu "Newest releases".
- **Luồng thay thế:** 2a. Ngoài 15–30 s → FE chặn, không gửi. 5a. File không phải `audio/mpeg` hoặc > 10 MB → 400 `INVALID_AUDIO`. 5b. Không có genre → 400 `GENRE_REQUIRED`. 5c. `albumId` của artist khác → 403. 5d. Lỗi DB sau khi đã lưu file → xoá object vừa upload, không có dòng `song` nào.
- **Hậu điều kiện:** có đúng 1 `song`, đúng 1 credit `main`, ≥ 1 genre, `uploaded_time` = thời điểm commit (Rule 10).

#### UC-07 Phát nhạc và ghi lượt nghe

- **Tiền điều kiện:** đã đăng nhập (khách bấm phát → chuyển `/login`).
- **Luồng chính:** (1) Listener bấm một bài, kèm queue của danh sách đang xem. (2) Player phát qua một `HTMLAudioElement` duy nhất, đếm giây thực nghe. (3) Khi **dừng phát** (hết bài, next, chọn bài khác, đóng tab), FE gửi đúng 1 `POST /api/plays { songId, startedTime, secondListened }`. (4) BE lưu `play`, trả `isStream = secondListened >= 15`. (5) Hết bài → tự phát bài kế trong queue.
- **Luồng thay thế:** 2a. Pause rồi resume → vẫn là 1 play, thời gian pause không cộng. 3a. Đóng tab → gửi bằng `fetch(..., { keepalive: true })` trong `pagehide`. 4a. `secondListened` < 0 hoặc > thời lượng bài → 400 `INVALID_PLAY`. 4b. Bài đã bị gỡ → 404.
- **Hậu điều kiện:** mỗi lần dừng có đúng 1 dòng `play` (Rule 12, 14); play < 15 s vẫn nằm trong lịch sử (Rule 13).

#### UC-13 Tạo chart hằng ngày

- **Kích hoạt:** cron `0 0 0 * * *` múi giờ `Asia/Ho_Chi_Minh`, và lúc backend khởi động nếu hôm nay chưa có chart.
- **Luồng chính:** với mỗi type (song, artist, listener) × kỳ (7 ngày, tháng này, mọi lúc): tính stream (play ≥ 15 s, bỏ song đã gỡ) → xếp hạng (stream giảm dần, rồi tie-breaker Rule 23) → lấy top 10 → gán `previous_rank` từ chart gần nhất cùng type + kỳ (Rule 24). Ghi 9 chart trong **1 transaction**.
- **Luồng thay thế:** lỗi giữa chừng → rollback toàn bộ, chart cũ vẫn hiển thị.
- **Hậu điều kiện:** API `/api/charts/latest` trả `generatedTime` mới.

Sơ đồ ERD: [`ERD.png`](../ERD.png) (nguồn [`ERD.drawio`](../ERD.drawio)); schema thực thi: `database/init.sql`.

## 4. Yêu cầu chức năng

Ưu tiên MoSCoW: **M** bắt buộc (có trong Proposal, thiếu là không đạt) · **S** nên có (bổ sung khi thiết kế contract) · **C** có thể có.
Cột **Task** trỏ tới [sprint-plan](../sprints/sprint-plan.md); **Story** trỏ tới [user-stories](user-stories.md).

### 4.1 Tài khoản và phân quyền (ACC) — Proposal 2.1, 4.1 · owner Hoàng Anh (trừ artist profile: Linh)

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-ACC-01 | Khách đăng ký bằng username, email, mật khẩu | M | 2, 3 | US-01 | S1-HA-03, S1-HA-04 |
| FR-ACC-02 | Người dùng đăng nhập bằng username hoặc email, đăng xuất | M | 3 | US-01 | S1-HA-03, S1-HA-04 |
| FR-ACC-03 | Tài khoản mới luôn là listener | M | 1 | US-01 | S1-HA-03 |
| FR-ACC-04 | Listener tạo artist profile từ chính tài khoản đó và có ngay artist workspace, không cần tài khoản thứ hai | M | 1, 4 | US-03 | S1-L-04, S1-L-05 |
| FR-ACC-05 | Admin là tài khoản riêng, không thể có artist profile | M | 1 | US-03 | S1-L-04 |
| FR-ACC-06 | Người dùng đổi username, email, mật khẩu của mình | M | 2, 3 | US-02 | S1-HA-03, S2-HA-04 |
| FR-ACC-07 | Mỗi API và trang chỉ mở cho đúng vai trò (bảng §4.10) | M | 19, 26 | US-01 | S1-HA-03, S1-HA-04 |

### 4.2 Kiểm duyệt catalogue (MOD) — Proposal 2.9, 4.2 · owner Hoàng Anh (API/UI), Linh (logic dữ liệu)

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-MOD-01 | Admin xem danh sách song/album/artist, tìm theo từ khoá, lọc đã gỡ / chưa gỡ | M | 28 | US-12 | S2-L-04, S2-HA-03, S2-HA-04 |
| FR-MOD-02 | Admin sửa thông tin sai của song (tên, genre), album (tên), artist (tên) | M | 5 | US-12 | S2-L-04, S2-HA-03, S2-HA-04 |
| FR-MOD-03 | Admin gỡ song/album/artist; hệ thống ghi admin nào gỡ, lúc nào; item bị ẩn với listener | M | 28 | US-12 | S2-L-04, S2-HA-03, S2-HA-04 |
| FR-MOD-04 | Admin khôi phục item đã gỡ | S | 28 | US-12 | S2-L-04, S2-HA-03, S2-HA-04 |
| FR-MOD-05 | Admin thêm, đổi tên, xoá genre | M | 11 | US-12 | S2-L-04, S2-HA-03, S2-HA-04 |

### 4.3 Artist workspace (STU) — Proposal 2.2, 4.3 · owner Linh

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-STU-01 | Artist upload bài: MP3, 15–30 giây, có tên và ≥ 1 genre; album và featured artist tuỳ chọn | M | 5–10 | US-04 | S1-L-04, S1-L-05 |
| FR-STU-02 | Artist tạo album và sửa album sau này | M | 7 | US-13 | S2-L-03 |
| FR-STU-03 | Artist sửa thông tin bài của mình (main artist) | M | 5, 6, 9 | US-13 | S2-L-03 |
| FR-STU-04 | Trang liệt kê bài của mình kèm số stream từng bài | M | 13 | US-13 | S1-L-05, S2-L-03 |
| FR-STU-05 | Artist sửa tên nghệ danh và avatar | S | | US-13 | S3-L-01 |

### 4.4 Khám phá và phát nhạc (DIS, PLY) — Proposal 2.3, 2.4, 4.4 · owner Linh (DIS), Tuấn Anh (PLY)

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-DIS-01 | Tìm theo từ khoá, kết quả gồm song, artist, album | M | 28 | US-11 | S2-L-02 |
| FR-DIS-02 | Duyệt "Newest releases" theo thời điểm phát hành | M | 10, 28 | US-05 | S1-L-02, S1-L-05 |
| FR-DIS-03 | Duyệt theo genre | M | 5 | US-05, US-10 | S1-L-02, S2-L-01 |
| FR-DIS-04 | Duyệt theo artist; mở trang artist xem profile | M | 22 | US-10 | S2-L-01 |
| FR-DIS-05 | Mở album xem danh sách bài | M | 6, 7 | US-10 | S2-L-01 |
| FR-DIS-06 | Mở bài trực tiếp từ chart | M | | US-14 | S2-TA-02 |
| FR-PLY-01 | Phát một bài đến hết, pause, resume, skip sang bài kế trong queue | M | 12 | US-06 | S1-TA-03 |
| FR-PLY-02 | Mỗi lần dừng phát tạo đúng 1 play (listener, song, thời điểm bắt đầu, số giây đã nghe) | M | 12, 14, 27 | US-06 | S1-TA-02, S1-TA-03 |
| FR-PLY-03 | Play ≥ 15 giây là stream; play ngắn hơn vẫn nằm trong lịch sử | M | 13 | US-06 | S1-TA-02 |

### 4.5 Thư viện cá nhân (LIB) — Proposal 2.5, 2.6, 4.5 · owner Hoàng Anh

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-LIB-01 | Tạo không giới hạn playlist, đổi tên, xoá, đặt public/private | M | 15 | US-07 | S2-HA-01, S2-HA-02 |
| FR-LIB-02 | Xem playlist public của người khác | M | 15 | US-07 | S2-HA-01, S2-HA-02 |
| FR-LIB-03 | Thêm, xoá bài trong playlist, đổi thứ tự phát | M | 16 | US-07 | S2-HA-01, S2-HA-02 |
| FR-LIB-04 | Like / unlike bài; xem mọi bài đã like ở Liked Songs, tách biệt playlist | M | 17 | US-08 | S2-HA-01, S2-HA-02 |
| FR-LIB-05 | Follow / unfollow artist; số follower cập nhật ngay; xem danh sách đang follow | M | 18 | US-09 | S2-HA-01, S2-HA-02 |

### 4.6 Charts (CHT) — Proposal 2.7, 4.6 · owner Tuấn Anh

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-CHT-01 | Ba chart top 10: song, artist, listener | M | 22, 23, 27 | US-14 | S2-TA-01, S2-TA-02 |
| FR-CHT-02 | Mỗi chart chuyển được giữa 7 ngày qua, tháng này, mọi lúc | M | | US-14 | S2-TA-01, S2-TA-02 |
| FR-CHT-03 | Hệ thống tạo chart mỗi ngày lúc 00:00, admin không tạo | M | 21 | US-14 | S2-TA-01 |
| FR-CHT-04 | Mỗi vị trí hiện up / down / unchanged / new entry | M | 24 | US-14 | S2-TA-01, S2-TA-02 |
| FR-CHT-05 | Hiện thời điểm chart được cập nhật | M | | US-14 | S2-TA-02 |

### 4.7 Thống kê listener (LST) — Proposal 2.8, 4.7 · owner Tuấn Anh

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-LST-01 | Lịch sử nghe, mới nhất trước, lọc theo ngày | M | 13 | US-15 | S2-TA-03 |
| FR-LST-02 | Top song, artist, genre theo kỳ người dùng chọn | M | 13, 26 | US-15 | S2-TA-03 |
| FR-LST-03 | Tổng thời gian nghe theo ngày, tuần, tháng | M | 26 | US-15 | S2-TA-03 |
| FR-LST-04 | Vị trí trên listener chart nếu lọt top 10 | M | | US-15 | S2-TA-03 |

### 4.8 Artist analytics (ANL) — Proposal 2.8, 4.8 · owner Tuấn Anh

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-ANL-01 | Tổng stream mọi lúc hoặc theo kỳ | M | 22, 27 | US-16 | S3-TA-01 |
| FR-ANL-02 | Monthly listeners | M | 25 | US-16 | S3-TA-01 |
| FR-ANL-03 | Bài của mình xếp theo stream, kèm thay đổi so với kỳ trước | M | 22 | US-16 | S3-TA-01 |
| FR-ANL-04 | Số follower, số follower mới trong 7 và 30 ngày | M | 19 | US-16 | S3-TA-01 |
| FR-ANL-05 | Danh sách người follow mình | M | 19 | US-16 | S3-TA-01 |
| FR-ANL-06 | Stream theo giờ trong ngày | M | | US-16 | S3-TA-01 |
| FR-ANL-07 | Vị trí hiện tại trên các chart | M | | US-16 | S3-TA-01 |

### 4.9 Admin dashboard (ADM) — Proposal 4.9 · owner Tuấn Anh (API), Hoàng Anh (UI)

| ID | Yêu cầu | Ưu tiên | Rule | Story | Task |
|---|---|---|---|---|---|
| FR-ADM-01 | Xem cả ba chart | M | | US-17 | S3-HA-02 |
| FR-ADM-02 | Tổng số bài, user, artist, stream theo ngày | M | 26 | US-17 | S3-TA-02, S3-HA-02 |
| FR-ADM-03 | Danh sách follower và thống kê follower của mọi artist | M | 20 | US-17 | S3-TA-02, S3-HA-02 |

### 4.10 Ma trận phân quyền

✅ được phép · 🔒 chỉ dữ liệu của mình · — không được (API trả 401/403, UI chuyển trang).

| Chức năng | Khách | Listener | Artist | Admin |
|---|---|---|---|---|
| Xem catalogue, tìm kiếm, chart, playlist public | ✅ | ✅ | ✅ | ✅ |
| Phát nhạc, ghi play | — | ✅ | ✅ | ✅ |
| Playlist, like, follow | — | 🔒 | 🔒 | 🔒 |
| Tạo artist profile | — | ✅ | — (đã có) | — (Rule 1) |
| Upload, quản lý bài/album (`/api/studio/**`) | — | — | 🔒 | — |
| Thống kê listener (`/api/stats/me/**`) | — | 🔒 | 🔒 | 🔒 |
| Artist analytics (`/api/stats/artist/**`) | — | — | 🔒 (Rule 19) | — |
| Kiểm duyệt, genre (`/api/admin/catalog/**`, `/api/admin/genres/**`) | — | — | — | ✅ |
| Dashboard, follower mọi artist (`/api/admin/stats/**`) | — | — | — | ✅ (Rule 20) |

Bản thực thi: bảng prefix URL ở [AGENTS.md §4](../../AGENTS.md#4-ranh-giới-module-để-không-phải-sửa-code-của-nhau) và `SecurityConfig`.

## 5. Luật nghiệp vụ

28 rule của Proposal §3, kèm nơi kiểm tra và owner: [`business-rules.md`](business-rules.md). Không chép lại ở đây. Mọi FR, story, test và PR trích số rule (vd "Rule 16").

## 6. Yêu cầu phi chức năng

Cột **Kiểm tra** là cách chứng minh đạt; thiếu bằng chứng thì yêu cầu được coi là chưa đạt.

| ID | Yêu cầu | Kiểm tra |
|---|---|---|
| **Bảo mật** | | |
| NFR-SEC-01 | Mật khẩu chỉ lưu hash BCrypt (strength 10), không bao giờ trả về qua API | Test `register_storesOnlyBcryptHash_rule3` |
| NFR-SEC-02 | Xác thực bằng JWT HS256 ký bằng `JWT_SECRET` ≥ 32 ký tự, hết hạn sau `JWT_EXPIRATION_MINUTES` (mặc định 1440) | Test security; ADR [0003](../adr/0003-stateless-jwt-auth.md) |
| NFR-SEC-03 | Mọi endpoint ngoài nhóm public trả 401 khi không có token, 403 khi sai vai trò, body là `ErrorResponse` | Test controller mỗi module |
| NFR-SEC-04 | Artist và listener chỉ đọc được dữ liệu của mình: `userId`/`artistId` lấy từ token, không nhận từ request | Test stats (Rule 19, 26) |
| NFR-SEC-05 | Lỗi không mong đợi trả 500 `INTERNAL_ERROR`, không lộ stacktrace | Test `GlobalExceptionHandler` |
| NFR-SEC-06 | Không commit secret, `.env`, file `.mp3`; secret dev chỉ là giá trị mặc định | Review PR, `.gitignore` |
| NFR-SEC-07 | File nhạc/ảnh chỉ truy cập qua presigned URL hạn 1 giờ | Test storage |
| **Toàn vẹn dữ liệu** | | |
| NFR-DAT-01 | Các rule cấu trúc (1, 2, 4, 5, 8, 9, 11, 16, 28 và `second_listened <= duration`) được DB chặn bằng constraint/trigger, kể cả khi ghi ngoài API | Chạy `init.sql` + seed không lỗi; ADR [0002](../adr/0002-business-rules-in-database.md) |
| NFR-DAT-02 | Upload bài, đổi thứ tự playlist, tạo 9 chart: mỗi thao tác là 1 transaction, lỗi thì không để lại dữ liệu dở dang | Test service tương ứng |
| NFR-DAT-03 | Gỡ là soft delete, không mất lịch sử play và chart | ADR [0005](../adr/0005-soft-delete-moderation.md) |
| **Hiệu năng** (đo trên máy dev với dữ liệu demo: 177 bài, ≈ 20.000 play) | | |
| NFR-PER-01 | API đọc danh sách (newest, artist, playlist, search) không N+1: ≤ 5 câu SQL mỗi request | Bật log SQL khi test (S3-L-02) |
| NFR-PER-02 | Trang chart và thống kê đọc dữ liệu đã tính sẵn hoặc 1 truy vấn tổng hợp có index; phản hồi < 1 giây *(đề xuất, nhóm cần chốt)* | Đo bằng DevTools trước demo |
| NFR-PER-03 | Phân trang mọi danh sách có thể lớn: `size` mặc định 20, tối đa 100 | Contract `docs/api/README.md` §1 |
| **Khả dụng (usability)** | | |
| NFR-USA-01 | Giao diện theo design system Muzique: nền tối, token màu, component `components/ui`, icon `lucide-react` | Review PR có ảnh chụp |
| NFR-USA-02 | Responsive từ 375 px | Kiểm tra DevTools ở 375 px |
| NFR-USA-03 | Mỗi trang có trạng thái đang tải, lỗi (kèm thử lại), rỗng | Checklist tích hợp |
| NFR-USA-04 | Lighthouse Accessibility ≥ 80 trên trang chủ | Lighthouse (S3-L-01) |
| NFR-USA-05 | Lỗi nghiệp vụ hiện thông điệp dễ hiểu cạnh chỗ thao tác (vd dưới form) | Checklist tích hợp |
| **Bảo trì và vận hành** | | |
| NFR-MNT-01 | Module backend chỉ gọi nhau qua package `api/`; entity khác module tham chiếu bằng ID | Review PR; AGENTS.md §4 |
| NFR-MNT-02 | Mỗi rule có ≥ 1 test mang số rule; mỗi tiêu chí chấp nhận có test hoặc bước kiểm tra thủ công ghi lại | [user-stories](user-stories.md#cách-viết-và-truy-vết-tiêu-chí) |
| NFR-MNT-03 | Dựng lại toàn bộ môi trường từ máy sạch chỉ bằng các lệnh trong README, < 15 phút | Tập demo S3 (`git clone` → README) |
| NFR-MNT-04 | `./mvnw test` và `npm run lint && npm run build` pass trên `main` mọi lúc | Integration check 21:00 hằng ngày |

## 7. Lịch sử phiên bản

| Phiên bản | Ngày | Thay đổi |
|---|---|---|
| 1.0 | 16/12/2026 | Bản đầu: chuyển Proposal §2, §4 thành FR có mã, thêm use case, ma trận phân quyền, NFR, truy vết tới story và task |

Quy tắc đổi yêu cầu: [quy trình §7](../process/quy-trinh-du-an.md#7-quản-lý-thay-đổi). Đổi FR/NFR → tăng phiên bản ở bảng trên, sửa story liên quan **trong cùng PR `shared:`**.
