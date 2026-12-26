# Ôn bảo vệ — Hoàng Anh (Muzique, Group 5)

> Tài liệu ôn cho buổi bảo vệ môn Database Lab. Mọi chi tiết lấy từ code hiện tại: [`database/init.sql`](../../database/init.sql), [`docs/ERD.drawio`](../ERD.drawio), các module backend `security`, `auth`, `user`, `library`, `admin`, seed trong `database/seed/`.
> Cách dùng: đọc **§0** và **§10** (bộ câu hỏi) trước; còn thời gian thì đọc từ §2 đến §6. Ô "**Câu chốt**" là câu nên nói đầu tiên khi bị hỏi.

## Mục lục

0. [Giới thiệu 30 giây và 7 câu phải thuộc](#0-giới-thiệu-30-giây-và-7-câu-phải-thuộc)
1. [Hoàng Anh đã làm những gì](#1-hoàng-anh-đã-làm-những-gì)
2. [ERD: từng thực thể, từng quan hệ](#2-erd-từng-thực-thể-từng-quan-hệ)
3. [Từ ERD sang bảng (mapping)](#3-từ-erd-sang-bảng-mapping)
4. [Schema: từng bảng, khoá, ràng buộc](#4-schema-từng-bảng-khoá-ràng-buộc)
5. [Trigger: 6 hàm, 12 trigger](#5-trigger-6-hàm-12-trigger)
6. [Index: đặt ở đâu, vì sao, chứng minh thế nào](#6-index-đặt-ở-đâu-vì-sao-chứng-minh-thế-nào)
7. [Các câu SQL trong phần việc của Hoàng Anh](#7-các-câu-sql-trong-phần-việc-của-hoàng-anh)
8. [Dữ liệu demo (seed)](#8-dữ-liệu-demo-seed)
9. [Bảo mật và mấy quyết định kỹ thuật khác](#9-bảo-mật-và-mấy-quyết-định-kỹ-thuật-khác)
10. [Bộ câu hỏi bảo vệ và cách trả lời](#10-bộ-câu-hỏi-bảo-vệ-và-cách-trả-lời)
11. [Kịch bản SQL chạy trực tiếp trước cô](#11-kịch-bản-sql-chạy-trực-tiếp-trước-cô)
12. [Mẹo nhớ](#12-mẹo-nhớ)

---

## 0. Giới thiệu 30 giây và 7 câu phải thuộc

**Giới thiệu (nói khi cô hỏi "em làm phần gì"):**

> "Em phụ trách phần tài khoản và phân quyền, thư viện cá nhân (playlist, bài đã thích, theo dõi nghệ sĩ), kiểm duyệt catalogue của admin và dashboard admin. Về cơ sở dữ liệu, em vẽ và sửa ERD, viết phần ánh xạ sang lược đồ quan hệ, các bảng User, Playlist, Follow, Liked_Song, Playlist_Song, sinh toàn bộ dữ liệu demo, và em là người đo để chứng minh các index trên bảng Play có tác dụng."

**7 câu phải thuộc:**

1. **Play là quan hệ M:N giữa Listener và Song**, khoá chính là `(user_id, song_id, started_time)`. Một người nghe lại một bài nhiều lần, mỗi lần khác thời điểm bắt đầu. Không ai tra cứu một lượt nghe theo mã, nên bỏ `play_id`.
2. **Removes là quan hệ 1:N (một admin gỡ nhiều item)**, nên được ánh xạ thành khoá ngoại `removed_by` ở phía N (song, album, artist). `removed_by IS NULL` nghĩa là chưa bị gỡ. Không cần cột `is_removed`.
3. **User → Listener/Admin: chuyên biệt hoá rời nhau và toàn phần**, lưu chung một bảng `app_user` có cột `role` (cách 8C), vì Listener và Admin không có thuộc tính riêng.
4. **Listener → Artist: chuyên biệt hoá bộ phận**, Artist có thuộc tính riêng nên có bảng riêng `artist`, khoá `artist_id` vừa là khoá chính vừa là khoá ngoại tới `app_user`.
5. **Trigger dùng cho rule cần đọc bảng khác**, CHECK không làm được (ví dụ "removed_by phải là admin" phải tra `role` trong `app_user`).
6. **Index chỉ có tác dụng khi dữ liệu lớn và lọc ra ít dòng.** Với 3 triệu lượt nghe: chart theo ngày từ 130 ms còn 6 ms; analytics của nghệ sĩ từ 217 ms còn 19 ms.
7. **Thuộc tính dẫn xuất không lưu**: `is_stream = second_listened ≥ 15`, `rank_change` tính từ `chart_rank` và `previous_rank`.

---

## 1. Hoàng Anh đã làm những gì

### 1.1 Phạm vi sở hữu (theo `AGENTS.md`)

| Mảng | Đặc tả | Backend | Frontend |
|---|---|---|---|
| Tài khoản và phân quyền | 4.1 | `security`, `auth`, `user` | `(auth)/login`, `register`, `(main)/account`, `proxy.ts` |
| Kiểm duyệt catalogue | 4.2 | `admin` (gọi `CatalogModerationApi` của Linh) | `admin/catalog`, `admin/genres` |
| Thư viện cá nhân | 4.5 | `library` | `(main)/library/*`, `(main)/playlists/*` |
| Dashboard admin | 4.9 | (API stats của Tuấn Anh) | `admin/dashboard` |
| Giao diện chung | | `common` (lỗi, phân trang, CORS) | `components/ui`, `components/layout` |
| Dữ liệu demo | | `tools/seed/SeedGenerator.java` | `database/seed/10_users.sql`, `20_catalog.sql`, `30_library.sql` |

### 1.2 Các PR đã merge

| PR | Nội dung |
|---|---|
| #1, #5 | Sprint plan, contract API, SRS, user stories, quy trình, ADR |
| #2, #6 | Design system Muzique, UI kit, app shell (sidebar, header) |
| #4 | CI: chạy `./mvnw test` và `npm run lint/build` cho mọi PR |
| (Sprint 0) | Khung monorepo, `common` (xử lý lỗi, `PageResponse`), **auth JWT + đăng ký/đăng nhập (Rules 2, 3)**, trang login/register, route guard |
| #8 | Bộ dữ liệu demo từ Deezer (177 bài) và service đẩy mp3 lên S3 |
| #9 | Giao diện kiểm duyệt, quản lý thể loại, cài đặt tài khoản |
| #15 | **API kiểm duyệt catalogue và quản lý thể loại (Rules 11, 28)** |
| #16 | **API playlist, bài đã thích, theo dõi (Rules 15–18)** |
| #17 | Giao diện thư viện: playlist, bài đã thích, đang theo dõi |
| #18 | Seed thư viện: playlist, bài đã thích, follow cho tài khoản demo |
| #19 | Dashboard admin: tổng số liệu, stream theo ngày, chart, follower |
| #20 | Trở thành artist ngay trên trang tài khoản |
| #21, #23 | Kịch bản demo, đánh dấu task xong |
| **#28** | **Sửa ERD: Play thành quan hệ M:N, chỉ giữ `removed_by`** (đổi `init.sql`, seed, code, docs, ADR 0006) |
| #29 | Sửa lỗi giờ lệch 7 tiếng khi lưu `started_time` |
| #30 | Tab "Phân tích" và thanh phát nhạc trong Studio |

Đang chờ merge: #31 (mô tả nghiệp vụ mới nhất), #32 (bộ đo index `database/bench/`), #33 (PDF proposal mới nhất).

### 1.3 Các rule Hoàng Anh chịu trách nhiệm

| Rule | Nội dung | Kiểm tra ở đâu |
|---|---|---|
| 1 | Artist cũng là listener, không thể là admin | Trigger `artist_owner_is_listener`, `app_user_admin_has_no_artist` |
| 2 | Username và email duy nhất | `UNIQUE` trong `app_user` + `AuthService` kiểm tra trước (không phân biệt hoa thường) |
| 3 | Mật khẩu chỉ lưu dạng băm | BCrypt (`PasswordEncoder`), cột `password_hash` |
| 15 | Playlist do đúng 1 user tạo, public hoặc private | `playlist.user_id NOT NULL`, `is_public DEFAULT FALSE` |
| 16 | Một bài xuất hiện tối đa 1 lần trong playlist | `PRIMARY KEY (playlist_id, song_id)` |
| 17 | Bài đã thích tách biệt khỏi playlist | Bảng riêng `liked_song` |
| 18 | Follow/unfollow; unfollow xoá dòng | Bảng `follow`, xoá dòng khi unfollow |
| 20 | Admin xem follower của mọi artist | Dashboard admin |
| 28 | Admin gỡ item thì ghi admin nào gỡ; item bị gỡ ẩn với listener | `removed_by` + trigger `*_removed_by_is_admin` + mọi truy vấn listener lọc `removed_by IS NULL` |

---

## 2. ERD: từng thực thể, từng quan hệ

Sơ đồ: [`docs/ERD.png`](../ERD.png). Tổng cộng **9 kiểu thực thể** (User, Listener, Admin, Artist, Album, Song, Genre, Playlist, Chart; trong đó Listener, Admin, Artist là lớp con) và **15 kiểu quan hệ**.

### 2.1 Thực thể

| Thực thể | Thuộc tính | Khoá | Ghi chú |
|---|---|---|---|
| **User** | user_id, username, email, password_hash, role, created_time | user_id | Lớp cha của Listener và Admin |
| **Listener** | (kế thừa) | | Lớp con của User, `role = 'listener'` |
| **Admin** | (kế thừa) | | Lớp con của User, `role = 'admin'` |
| **Artist** | artist_name | (kế thừa user_id) | Lớp con của Listener |
| **Album** | album_id, title | album_id | |
| **Song** | song_id, title, duration, file_url, uploaded_time | song_id | duration 15–30 giây |
| **Genre** | genre_id, genre_name | genre_id | genre_name duy nhất |
| **Playlist** | playlist_id, name, is_public, created_time | playlist_id | |
| **Chart** | chart_id, chart_type, period, generated_time | chart_id | 9 chart mỗi ngày (3 loại × 3 kỳ) |

Không có thực thể yếu. Play **không còn** là thực thể (xem 2.4).

### 2.2 Chuyên biệt hoá (specialization)

| Lớp cha | Lớp con | Ràng buộc | Xác định bởi | Ý nghĩa |
|---|---|---|---|---|
| User | Listener, Admin | **Rời nhau (disjoint), toàn phần (total)** | Thuộc tính `role` | Mỗi tài khoản là listener hoặc admin, không bao giờ cả hai, không có loại thứ ba |
| Listener | Artist | **Bộ phận (partial)**, một lớp con | Người dùng tự tạo hồ sơ artist | Listener có thể là artist hoặc không; admin không thể là artist (Rules 1, 4) |

- **Disjoint**: ký hiệu chữ **d** trong vòng tròn. **Total**: đường đôi từ User xuống vòng tròn.
- Listener → Artist không có vòng tròn d/o vì chỉ có **một** lớp con; dùng ký hiệu ⊂ trên đường nối.

### 2.3 Quan hệ (15 kiểu)

| Quan hệ | Giữa | Bậc | Tham gia | Thuộc tính | Rule |
|---|---|---|---|---|---|
| **Owns** | Artist – Album | 1 : N | Artist bộ phận, Album **toàn phần** | | 7 |
| **Contains** | Album – Song | 1 : N | Cả hai bộ phận | | 6 |
| **Performs** | Artist – Song | M : N | Artist bộ phận, Song **toàn phần** | credit_role | 8, 9 |
| **BelongsTo** | Song – Genre | M : N | Song **toàn phần**, Genre bộ phận | | 5 |
| **Follows** | Listener – Artist | M : N | Cả hai bộ phận | followed_time | 18 |
| **Likes** | Listener – Song | M : N | Cả hai bộ phận | liked_time | 17 |
| **Creates** | Listener – Playlist | 1 : N | Listener bộ phận, Playlist **toàn phần** | | 15 |
| **Includes** | Playlist – Song | M : N | Cả hai bộ phận | added_time, position | 16 |
| **Plays** | Listener – Song | M : N | Cả hai bộ phận | started_time, second_listened, is_stream (dẫn xuất) | 12, 13, 14 |
| **RanksSong** | Chart – Song | M : N | Cả hai bộ phận | chart_rank, total_stream, distinct_listener, total_listening_time, reached_time, previous_rank, rank_change (dẫn xuất) | 23, 24 |
| **RanksArtist** | Chart – Artist | M : N | Cả hai bộ phận | như RanksSong | 22 |
| **RanksListener** | Chart – Listener | M : N | Cả hai bộ phận | như RanksSong nhưng không có distinct_listener | 23 |
| **RemovesArtist** | Admin – Artist | 1 : N | Cả hai bộ phận | (không có) | 28 |
| **RemovesAlbum** | Admin – Album | 1 : N | Cả hai bộ phận | (không có) | 28 |
| **RemovesSong** | Admin – Song | 1 : N | Cả hai bộ phận | (không có) | 28 |

**Cách đọc "toàn phần" (đường đôi):** mỗi thực thể bên đó **bắt buộc** tham gia quan hệ.
- Album toàn phần trong Owns: album nào cũng phải thuộc một artist.
- Song toàn phần trong Performs: bài nào cũng phải có ít nhất một artist.
- Song toàn phần trong BelongsTo: bài nào cũng phải có ít nhất một thể loại.
- Playlist toàn phần trong Creates: playlist nào cũng có người tạo.
- Song **bộ phận** trong Contains: có bài không thuộc album nào (single, Rule 6).

### 2.4 Vì sao Plays là quan hệ chứ không phải thực thể

> **Câu chốt:** "Về bản chất, một lượt nghe chỉ là sự kiện *listener này nghe bài này lúc này*. Nó không có định danh riêng có nghĩa nghiệp vụ, không ai tìm một lượt nghe theo mã, và không quan hệ với thứ gì khác ngoài Listener và Song. Nên em mô hình nó là quan hệ M:N Plays có thuộc tính."

- Bản proposal cũ: thực thể Play có `play_id` + 2 quan hệ 1:N (Plays: Listener–Play, PlayedIn: Song–Play).
- Bản mới: một quan hệ M:N **Plays** giữa Listener và Song, thuộc tính `started_time`, `second_listened`, `is_stream` (dẫn xuất).
- Vấn đề M:N thông thường: khoá của bảng quan hệ là (khoá bên này, khoá bên kia), tức mỗi cặp chỉ một dòng. Nhưng một người **nghe lại** một bài nhiều lần (Rule 14). Giải pháp: **thêm `started_time` vào khoá** → `(user_id, song_id, started_time)`.
- Vì sao `started_time` đủ để phân biệt: cùng một người không thể *bắt đầu* nghe cùng một bài hai lần ở cùng một thời điểm.
- Giống ví dụ cô chữa: quan hệ **Register** giữa Group và Lab là hình thoi có thuộc tính start_time, end_time; việc nâng lên thực thể hay không là quyết định theo nghiệp vụ.
- Lợi ích thêm: gửi lại đúng một lượt nghe (mạng chập chờn, client gửi 2 lần) thì khoá chính chặn trùng; code dùng `INSERT … ON CONFLICT DO NOTHING` nên lần gửi thứ hai được bỏ qua, không thành hai dòng.

**Nếu cô hỏi "khoá 3 cột thì có nhược điểm gì?"**
- Khoá to hơn (3 cột), index khoá chính nặng hơn (137 MB với 3 triệu dòng).
- Bảng nào muốn tham chiếu tới một lượt nghe sẽ phải mang theo 3 cột. Nhưng trong hệ thống **không có bảng nào** tham chiếu tới Play, nên nhược điểm này không xảy ra.
- Nếu sau này có nghiệp vụ cần trỏ tới một lượt nghe (ví dụ "báo cáo lượt nghe gian lận"), lúc đó mới nên nâng lên thực thể có `play_id`.

### 2.5 Vì sao Removes không có bảng riêng và không có `removed_time`, `is_removed`

> **Câu chốt:** "Removes là quan hệ 1:N: một admin gỡ được nhiều bài, mỗi bài chỉ bị một admin gỡ. Theo quy tắc ánh xạ, quan hệ 1:N được ánh xạ thành khoá ngoại ở phía N, nên em thêm cột `removed_by` vào song, album, artist. Không cần bảng riêng."

- **Không có bảng riêng**: bảng riêng chỉ cần cho M:N (hoặc khi muốn tránh quá nhiều NULL). 1:N gộp vào phía N là đủ.
- **Không có `is_removed`**: trước đây là thuộc tính dẫn xuất ("item bị gỡ khi tham gia quan hệ Removes"). Nó luôn suy ra được từ `removed_by IS NOT NULL`, lưu thêm là thừa và có nguy cơ lệch.
- **Không có `removed_time`**: nhóm quyết định nghiệp vụ chỉ cần biết **ai** gỡ. Thêm nữa, trong ERD của môn, thuộc tính đặt trên quan hệ 1:N vẫn hợp lệ (ánh xạ về phía N), nhưng nhóm muốn ERD gọn và đúng nhu cầu (ADR 0006).
- **`removed_by` không vẽ trong ERD** vì nó là khoá ngoại, tức chính là quan hệ Removes. ERD vẽ quan hệ, lược đồ mới có cột khoá ngoại.
- **Vì sao "gỡ" là gán `removed_by` chứ không xoá dòng (soft delete)**: lịch sử nghe, chart đã chốt, playlist của người khác vẫn tham chiếu tới bài đó. Xoá thật sẽ vỡ khoá ngoại hoặc làm sai thống kê cũ. Admin còn **khôi phục** được (gán lại `NULL`).
- **NULL nhiều có sao không**: đa số item chưa bị gỡ nên `removed_by` phần lớn là NULL. Nếu tách bảng `removal(song_id, admin_id)` thì hết NULL nhưng mọi truy vấn listener phải thêm `NOT EXISTS`/`LEFT JOIN`. Với số item bị gỡ rất ít, cột nullable đơn giản và nhanh hơn.

### 2.6 Thuộc tính dẫn xuất (vẽ ellipse nét đứt)

| Thuộc tính | Ở đâu | Tính bằng |
|---|---|---|
| is_stream | Plays | `second_listened >= 15` (Rule 13) |
| rank_change | RanksSong/Artist/Listener | So `chart_rank` với `previous_rank`: lên / xuống / giữ nguyên / mới vào (NULL) (Rule 24) |

Không lưu vì luôn tính lại được và không bao giờ bị lệch.

### 2.7 Vì sao Chart dùng quan hệ M:N có thuộc tính

- Một chart có tối đa 10 bài; một bài nằm trong nhiều chart (nhiều ngày, nhiều kỳ) → M:N.
- Thứ hạng, tổng stream, … là **thuộc tính của cặp (chart, bài)**, không của riêng chart hay riêng bài → đặt trên quan hệ.
- Chart là **ảnh chụp** mỗi ngày (ADR 0004): lưu lại để xem chart cũ và so thứ hạng với hôm trước, không phải tính lại từ hàng triệu lượt nghe mỗi lần mở trang.

---

## 3. Từ ERD sang bảng (mapping)

Theo các bước ánh xạ của Elmasri:

| Bước | Áp dụng trong Muzique |
|---|---|
| 1. Thực thể mạnh → bảng | `app_user`, `album`, `song`, `genre`, `playlist`, `chart` |
| 2. Thực thể yếu | Không có |
| 3. Quan hệ 1:1 | Không có (Listener–Artist là chuyên biệt hoá, xem bước 8) |
| 4. Quan hệ 1:N → khoá ngoại ở phía N | Owns → `album.artist_id`; Contains → `song.album_id` (NULL = single); Creates → `playlist.user_id`; RemovesX → `removed_by` |
| 5. Quan hệ M:N → bảng riêng | Performs → `song_artist`; BelongsTo → `song_genre`; Follows → `follow`; Likes → `liked_song`; Includes → `playlist_song`; **Plays → `play`**; RanksX → `chart_song`, `chart_artist`, `chart_listener` |
| 6. Thuộc tính đa trị | Không có |
| 7. Quan hệ bậc > 2 | Không có |
| 8. Chuyên biệt hoá | User → Listener/Admin: **8C** (một bảng + cột `role`); Listener → Artist: **8A** (bảng riêng `artist`, khoá chính = khoá ngoại tới `app_user`) |

### 3.1 Các cách ánh xạ chuyên biệt hoá (8A–8D) và lý do chọn

| Cách | Mô tả | Khi nào hợp |
|---|---|---|
| 8A | Bảng lớp cha + mỗi lớp con một bảng (khoá con = khoá cha) | Lớp con có thuộc tính riêng; mọi loại chuyên biệt hoá |
| 8B | Chỉ các bảng lớp con (mỗi bảng chép cả thuộc tính cha) | Chỉ khi **toàn phần** và **rời nhau** |
| 8C | Một bảng duy nhất + một cột phân loại | Lớp con **ít hoặc không có** thuộc tính riêng, **rời nhau** |
| 8D | Một bảng duy nhất + nhiều cột cờ boolean | Chồng lấp (overlapping) |

**User → Listener/Admin chọn 8C** (bảng `app_user`, cột `role`):
- Listener và Admin **không có thuộc tính riêng**. Tách bảng (8A) chỉ sinh ra hai bảng chỉ có mỗi cột khoá, và mọi lần đăng nhập phải JOIN.
- Rời nhau → một cột `role` với `CHECK (role IN ('listener','admin'))` là đủ, không thể vừa là cả hai.
- Toàn phần → `role NOT NULL`, không có giá trị thứ ba.
- **Nếu cô hỏi "8B được không (chỉ bảng listener và admin)?"**: được về mặt lý thuyết vì User toàn phần và rời nhau. Nhưng: (1) username và email phải duy nhất **trên cả hai bảng**, UNIQUE của SQL chỉ chạy trong một bảng, phải viết trigger; (2) Artist tham chiếu Listener, Removes tham chiếu Admin, còn chart_listener, follow… tham chiếu Listener, đăng nhập phải tìm ở cả hai bảng; (3) không có thuộc tính riêng nào để bù cho sự phức tạp đó.

**Listener → Artist chọn 8A** (bảng `artist`, `artist_id` là PK và FK tới `app_user`):
- Artist **có thuộc tính riêng** (`artist_name`, `removed_by`), và chỉ một phần listener là artist (bộ phận). Gộp vào `app_user` sẽ làm đa số dòng NULL ở các cột này.
- Khoá chính = khoá ngoại đảm bảo **mỗi tài khoản có tối đa một hồ sơ artist và mỗi hồ sơ thuộc đúng một tài khoản** (Rule 4).
- `artist_id` tham chiếu `app_user` (không có bảng listener riêng); trigger `artist_owner_is_listener` đảm bảo người đó có `role = 'listener'` (Rule 1).

### 3.2 Lược đồ quan hệ (16 bảng)

Khoá chính gạch chân (ở đây in **đậm**), khoá ngoại *nghiêng*.

1. app_user(**user_id**, username, email, password_hash, role, created_time)
2. artist(***artist_id***, artist_name, avatar_url, *removed_by*)
3. genre(**genre_id**, genre_name)
4. album(**album_id**, *artist_id*, title, cover_url, *removed_by*)
5. song(**song_id**, *album_id*, title, duration, file_url, cover_url, uploaded_time, *removed_by*)
6. song_artist(***song_id***, ***artist_id***, credit_role) — Performs
7. song_genre(***song_id***, ***genre_id***) — BelongsTo
8. follow(***user_id***, ***artist_id***, followed_time) — Follows
9. liked_song(***user_id***, ***song_id***, liked_time) — Likes
10. playlist(**playlist_id**, *user_id*, name, is_public, created_time)
11. playlist_song(***playlist_id***, ***song_id***, added_time, position) — Includes
12. play(***user_id***, ***song_id***, **started_time**, second_listened) — Plays
13. chart(**chart_id**, chart_type, period, generated_time)
14. chart_song(***chart_id***, ***song_id***, chart_rank, total_stream, distinct_listener, total_listening_time, reached_time, previous_rank)
15. chart_artist(***chart_id***, ***artist_id***, …như chart_song)
16. chart_listener(***chart_id***, ***user_id***, chart_rank, total_stream, total_listening_time, reached_time, previous_rank)

> Bảng tên `app_user` vì `user` là từ khoá của PostgreSQL.
> `avatar_url` và `cover_url` là đường dẫn ảnh hiển thị, có trong DB nhưng ERD không vẽ. Nếu cô hỏi: "đó là thuộc tính hiển thị thêm vào lúc làm giao diện, em chưa cập nhật lên ERD; đúng ra phải vẽ thêm vào Artist, Album, Song."

---

## 4. Schema: từng bảng, khoá, ràng buộc

### 4.1 Bảng của Hoàng Anh (chi tiết)

**`app_user`** — tài khoản
```sql
user_id        INT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
username       VARCHAR(50)  NOT NULL UNIQUE,            -- Rule 2
email          VARCHAR(100) NOT NULL UNIQUE,            -- Rule 2
password_hash  VARCHAR(255) NOT NULL,                   -- Rule 3 (BCrypt)
role           VARCHAR(10)  NOT NULL DEFAULT 'listener'
               CHECK (role IN ('listener', 'admin')),   -- chuyên biệt hoá rời nhau, toàn phần
created_time   TIMESTAMP    NOT NULL DEFAULT now()
```
- `GENERATED BY DEFAULT AS IDENTITY`: cột tự tăng chuẩn SQL (thay cho `SERIAL`). "BY DEFAULT" cho phép seed chèn id cố định (admin = 1, mai = 2, …) rồi đẩy sequence lên sau.
- `password_hash` dài 255 vì chuỗi BCrypt khoảng 60 ký tự, chừa chỗ nếu đổi thuật toán.
- UNIQUE của PostgreSQL **phân biệt hoa thường**; ứng dụng kiểm tra không phân biệt hoa thường trước khi lưu (`existsByUsernameIgnoreCase`). Muốn DB tự chặn "Minh" và "minh" thì cần `UNIQUE INDEX ON app_user (lower(username))` (điểm có thể cải tiến).

**`playlist`** — Rule 15
```sql
playlist_id   INT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
user_id       INT NOT NULL REFERENCES app_user(user_id) ON DELETE CASCADE,
name          VARCHAR(100) NOT NULL,
is_public     BOOLEAN NOT NULL DEFAULT FALSE,   -- mặc định private
created_time  TIMESTAMP NOT NULL DEFAULT now()
```

**`playlist_song`** — quan hệ Includes, Rule 16
```sql
playlist_id  INT NOT NULL REFERENCES playlist(playlist_id) ON DELETE CASCADE,
song_id      INT NOT NULL REFERENCES song(song_id) ON DELETE CASCADE,
added_time   TIMESTAMP NOT NULL DEFAULT now(),
position     INT NOT NULL CHECK (position >= 1),
PRIMARY KEY (playlist_id, song_id),                       -- Rule 16: mỗi bài 1 lần
CONSTRAINT uq_playlist_position UNIQUE (playlist_id, position)
    DEFERRABLE INITIALLY DEFERRED                         -- cho phép đổi thứ tự trong 1 transaction
```
- **Hai ràng buộc duy nhất**: PK chặn một bài xuất hiện hai lần; `uq_playlist_position` chặn hai bài cùng vị trí.
- **`DEFERRABLE INITIALLY DEFERRED`** là điểm hay để kể: khi đổi chỗ bài 1 và bài 2, giữa chừng sẽ có lúc hai dòng cùng `position`. PostgreSQL mặc định kiểm tra UNIQUE **ngay sau từng dòng**, nên lệnh đổi chỗ bị lỗi. Hoãn (defer) việc kiểm tra tới lúc `COMMIT` thì chỉ trạng thái cuối cùng cần hợp lệ. (Demo ở §11.)

**`liked_song`** — quan hệ Likes, Rule 17
```sql
user_id     INT NOT NULL REFERENCES app_user(user_id) ON DELETE CASCADE,
song_id     INT NOT NULL REFERENCES song(song_id) ON DELETE CASCADE,
liked_time  TIMESTAMP NOT NULL DEFAULT now(),
PRIMARY KEY (user_id, song_id)          -- thích 1 bài 1 lần
```
- Tách khỏi playlist (Rule 17): "Bài đã thích" không phải một playlist đặc biệt, nên không lẫn với các playlist khác và không có `position`.

**`follow`** — quan hệ Follows, Rule 18
```sql
user_id        INT NOT NULL REFERENCES app_user(user_id) ON DELETE CASCADE,
artist_id      INT NOT NULL REFERENCES artist(artist_id) ON DELETE CASCADE,
followed_time  TIMESTAMP NOT NULL DEFAULT now(),
PRIMARY KEY (user_id, artist_id)
-- index: idx_follow_artist (artist_id, followed_time)
```
- Unfollow = **xoá dòng** (Rule 18). Follow lại = dòng mới với `followed_time` mới. Vì vậy cột mô tả là "thời điểm follow gần nhất".

### 4.2 Các bảng còn lại (tóm tắt)

| Bảng | Khoá chính | Ràng buộc đáng nói |
|---|---|---|
| artist | artist_id (= user_id) | FK tới app_user `ON DELETE CASCADE`; `removed_by` FK tới app_user |
| genre | genre_id | `genre_name UNIQUE` (Rule 11) |
| album | album_id | `artist_id NOT NULL` (Album toàn phần trong Owns) |
| song | song_id | `album_id` cho phép NULL (single); `CHECK (duration BETWEEN 15 AND 30)`; `uploaded_time DEFAULT now()` (Rule 10) |
| song_artist | (song_id, artist_id) | `CHECK (credit_role IN ('main','featured'))`; **unique index một phần** `uq_song_one_main ON song_artist(song_id) WHERE credit_role = 'main'` (đúng 1 main, Rule 9) |
| song_genre | (song_id, genre_id) | `genre_id … ON DELETE RESTRICT`: không xoá được thể loại đang dùng (Rule 11) |
| play | (user_id, song_id, started_time) | `CHECK (second_listened BETWEEN 0 AND 30)` |
| chart | chart_id | `CHECK chart_type IN ('song','artist','listener')`, `CHECK period IN ('last_7_days','current_month','all_time')`, `UNIQUE (chart_type, period, generated_time)` |
| chart_song / _artist / _listener | (chart_id, item) | `CHECK (chart_rank BETWEEN 1 AND 10)`, `UNIQUE (chart_id, chart_rank)`, các tổng `>= 0`, `previous_rank` NULL = mới vào |

### 4.3 Hành vi khi xoá (ON DELETE)

| Khi xoá | Thì | Vì sao |
|---|---|---|
| Một user | Xoá theo: artist, follow, liked_song, playlist (→ playlist_song), play, chart_listener. **Nhưng bị chặn** nếu người đó là artist đã có album, bài hoặc vị trí trên chart artist (`album.artist_id`, `song_artist.artist_id`, `chart_artist.artist_id` không ghi `ON DELETE` → mặc định chặn) | Dữ liệu cá nhân thì xoá theo; còn bài và album là catalogue chung, có lượt nghe và chart, không được mất theo |
| Một album | **Bị chặn** nếu còn bài trong album (`song.album_id` không ghi `ON DELETE`) | Muốn bỏ album thì gỡ (`removed_by`) |
| Một song | Xoá theo: song_artist, song_genre, liked_song, playlist_song. **Không cho xoá** nếu còn play, chart_song tham chiếu | Lịch sử nghe và chart phải giữ nguyên. Thực tế bài **không bao giờ bị xoá**, chỉ bị gỡ (soft delete) |
| Một genre | **Bị chặn** nếu còn bài dùng (`RESTRICT`) | Rule 11 |
| Một playlist | Xoá theo: playlist_song | |
| Một chart | Xoá theo: chart_song/_artist/_listener | |

### 4.4 Rule nào kiểm ở đâu (tổng hợp)

| Cách | Rule |
|---|---|
| `PRIMARY KEY` | 4 (artist_id = user_id), 14 (play), 16 (playlist_song), mỗi bài thích/follow một lần |
| `UNIQUE` | 2 (username, email), 11 (genre_name), mỗi vị trí chart một item |
| `CHECK` | role, duration 15–30, second_listened 0–30, credit_role, chart_type, period, chart_rank 1–10 |
| `NOT NULL` + FK | 7 (album có artist), 15 (playlist có người tạo) |
| `ON DELETE RESTRICT` | 11 (không xoá genre đang dùng) |
| Unique index một phần | 9 (đúng một main artist) |
| **Trigger** | 1, 28, 5 + 8 + 9 (lúc COMMIT), chart đúng loại, second_listened ≤ duration |
| Ứng dụng | 12, 13 (stream ≥ 15 giây tính trong truy vấn), 17, 18, 19, 21–27 |

---

## 5. Trigger: 6 hàm, 12 trigger

> **Câu chốt:** "CHECK chỉ nhìn được các cột của **chính dòng đó**. Rule nào cần **đọc bảng khác** thì phải dùng trigger: ví dụ `removed_by` phải là admin thì phải tra `role` của người đó trong `app_user`."

| # | Hàm | Gắn vào | Khi nào | Kiểm tra | Rule |
|---|---|---|---|---|---|
| 1 | `trg_artist_owner_is_listener` | artist | BEFORE INSERT / UPDATE OF artist_id | Chủ hồ sơ artist phải có `role = 'listener'` | 1 |
| 2 | `trg_removed_by_is_admin` | artist, album, song (3 trigger) | BEFORE INSERT / UPDATE OF removed_by | `removed_by` (nếu khác NULL) phải là admin | 28 |
| 3 | `trg_admin_has_no_artist` | app_user | BEFORE UPDATE OF role | Không được đổi một người có hồ sơ artist thành admin | 1 |
| 4 | `trg_play_within_duration` | play | BEFORE INSERT / UPDATE | `second_listened` ≤ độ dài bài | (toàn vẹn) |
| 5 | `trg_chart_entry_type` | chart_song, chart_artist, chart_listener (3 trigger) | BEFORE INSERT / UPDATE | Dòng chart_song chỉ được trỏ tới chart loại 'song', … (dùng `TG_ARGV[0]`) | (toàn vẹn) |
| 6 | `trg_song_complete` | song (AFTER INSERT), song_artist và song_genre (AFTER UPDATE/DELETE) — 3 **constraint trigger DEFERRABLE INITIALLY DEFERRED** | **Lúc COMMIT** | Bài phải có đúng 1 main artist và ít nhất 1 thể loại | 5, 8, 9 |

### 5.1 Giải thích từng trigger bằng lời dễ nhớ

1. **"Artist phải là listener"** — khi tạo hồ sơ artist, tra `role` của user đó; là admin thì báo lỗi. Ứng dụng cũng chặn trước (trả 403 `ADMIN_CANNOT_BE_ARTIST`), trigger là lớp bảo vệ cuối ở DB.
2. **"Người gỡ phải là admin"** — mỗi lần gán `removed_by`, tra `role`. Dùng **một hàm cho ba bảng** (artist, album, song).
3. **"Admin không có hồ sơ artist" (chiều ngược lại của #1)** — #1 chỉ chặn lúc tạo artist. Nếu ai đó đổi `role` của một artist thành `admin` thì #1 không chạy, nên cần #3 trên `app_user`.
4. **"Nghe không quá độ dài bài"** — CHECK chỉ chặn được 0–30 (độ dài tối đa của mọi bài), còn độ dài **từng bài** nằm ở bảng `song`, nên phải tra bảng khác.
5. **"Chart đúng loại"** — `chart_song` chỉ được trỏ tới chart có `chart_type = 'song'`. Một hàm dùng chung cho 3 bảng, mỗi trigger truyền tham số loại mong đợi (`'song'`, `'artist'`, `'listener'`).
6. **"Bài phải đủ main artist và thể loại" — trigger hoãn (deferred)**:
   - Vấn đề con gà quả trứng: phải chèn `song` trước thì mới chèn được `song_artist`, `song_genre` (khoá ngoại). Nếu kiểm tra ngay lúc chèn `song` thì bài chưa có artist nào → luôn lỗi.
   - Giải pháp: **constraint trigger `DEFERRABLE INITIALLY DEFERRED`**, kiểm tra **lúc COMMIT**. Trong một transaction chèn đủ song + song_artist + song_genre rồi COMMIT là hợp lệ.
   - Vì vậy seed `20_catalog.sql` bọc trong `BEGIN … COMMIT`, và code Java dùng `@Transactional`.
   - Trigger trên song_artist/song_genre bắt UPDATE/DELETE: xoá artist chính cuối cùng hoặc thể loại cuối cùng của bài cũng bị chặn lúc COMMIT.
   - Chèn thêm một main thứ hai thì đã bị unique index `uq_song_one_main` chặn ngay.

### 5.2 Mẫu một hàm trigger (để giải thích cú pháp)

```sql
CREATE FUNCTION trg_removed_by_is_admin() RETURNS trigger AS $$
BEGIN
    IF NEW.removed_by IS NOT NULL
       AND (SELECT role FROM app_user WHERE user_id = NEW.removed_by) <> 'admin' THEN
        RAISE EXCEPTION 'removed_by (%) must be an admin', NEW.removed_by;
    END IF;
    RETURN NEW;          -- BEFORE trigger: trả NEW để cho phép ghi dòng
END $$ LANGUAGE plpgsql;

CREATE TRIGGER song_removed_by_is_admin
    BEFORE INSERT OR UPDATE OF removed_by ON song
    FOR EACH ROW EXECUTE FUNCTION trg_removed_by_is_admin();
```
- `NEW`: dòng sắp được ghi. `OLD`: dòng cũ (UPDATE/DELETE).
- `BEFORE … FOR EACH ROW`: chạy trước khi ghi từng dòng; `RAISE EXCEPTION` huỷ cả câu lệnh.
- `UPDATE OF removed_by`: chỉ chạy khi câu UPDATE có đụng tới cột đó (đỡ tốn khi sửa tên bài).
- Trigger hoãn phải là `AFTER` và `CREATE CONSTRAINT TRIGGER … DEFERRABLE INITIALLY DEFERRED`; hàm trả `NULL`.

---

## 6. Index: đặt ở đâu, vì sao, chứng minh thế nào

### 6.1 Danh sách index

**Tự động có** (PostgreSQL tự tạo index cho mọi `PRIMARY KEY` và `UNIQUE`): khoá chính của 16 bảng, `username`, `email`, `genre_name`, `(chart_type, period, generated_time)`, `(chart_id, chart_rank)`, `(playlist_id, position)`.

**Tự tạo trong `init.sql`:**

| Index | Phục vụ câu hỏi gì |
|---|---|
| `idx_album_artist ON album(artist_id)` | Album của một nghệ sĩ (trang artist) |
| `idx_song_album ON song(album_id)` | Danh sách bài của album |
| `idx_song_uploaded ON song(uploaded_time DESC)` | "Mới phát hành": sắp mới nhất trước |
| `uq_song_one_main ON song_artist(song_id) WHERE credit_role = 'main'` | **Ràng buộc** đúng một main artist (Rule 9); index duy nhất **một phần** |
| `idx_song_artist_artist ON song_artist(artist_id)` | Bài của một nghệ sĩ. PK `(song_id, artist_id)` chỉ tìm nhanh theo `song_id` |
| `idx_song_genre_genre ON song_genre(genre_id)` | Duyệt bài theo thể loại; kiểm tra thể loại còn được dùng không |
| `idx_follow_artist ON follow(artist_id, followed_time)` | Đếm follower, follower mới 7/30 ngày. PK `(user_id, artist_id)` chỉ tìm nhanh theo người follow |
| `idx_playlist_user ON playlist(user_id)` | Playlist của tôi |
| `idx_play_started ON play(started_time)` | Dashboard admin, chart theo ngày/tuần |
| `idx_play_song ON play(song_id, started_time)` | Analytics của nghệ sĩ (lọc theo bài và khoảng thời gian) |
| `idx_play_user ON play(user_id, started_time)` | Lịch sử nghe (gần như thừa, xem 6.3) |

**Quy luật dễ nhớ:**
1. **PostgreSQL không tự tạo index cho khoá ngoại.** Cột FK nào hay dùng để lọc hoặc join thì tạo index (`album.artist_id`, `song.album_id`, `playlist.user_id`).
2. **Khoá chính ghép chỉ tìm nhanh theo cột đầu.** `(song_id, artist_id)` tìm theo `song_id` được, tìm theo `artist_id` thì không → cần index chiều ngược lại (`idx_song_artist_artist`). Giống danh bạ sắp theo họ: tra theo họ thì nhanh, tra theo tên thì phải lật hết.
3. **Index ghép: cột lọc bằng (`=`) đứng trước, cột lọc khoảng (`>=`, `<`) đứng sau.** `idx_play_song (song_id, started_time)`: lọc `song_id = ?` rồi quét một khoảng `started_time`.

### 6.2 Chứng minh bằng số (bộ đo `database/bench/`, PR #32)

Dữ liệu: 3.020.004 lượt nghe, 20.077 user, 177 bài. Bảng `play` nặng 170 MB, các index của nó 400 MB.

| Câu query | Có index | Bỏ index |
|---|---:|---:|
| Admin: stream theo ngày, 7 ngày | **34 ms** | 108 ms (quét toàn bảng) |
| Chart bài hát, 1 ngày | **6 ms** | 130 ms |
| Analytics nghệ sĩ 1 bài, 30 ngày | **2 ms** | 28 ms |
| Analytics nghệ sĩ 1 bài, 365 ngày | **19 ms** | 217 ms |
| Lịch sử nghe 1 user | 0,09 ms | 0,16 ms (khoá chính dùng thay được) |
| Chart bài hát, 30 ngày | 195 ms | 213 ms (lợi ít) |
| Nghệ sĩ 22 bài, 365 ngày | 549 ms | **248 ms** (index làm chậm hơn) |

Chi phí: chèn 200.000 lượt nghe mất 12,7 giây khi có 3 index phụ, 11,5 giây khi không có.

### 6.3 Những điểm để "ăn điểm"

- **Ít dữ liệu thì index vô dụng**: DB demo 20.000 lượt nghe, PostgreSQL quét thẳng cả bảng vì rẻ hơn. Phải lên khoảng triệu dòng mới thấy.
- **Index chỉ thắng khi lọc ra ít dòng (độ chọn lọc cao)**. Chart cả tháng lọc ra khoảng 8% bảng → index gần như không giúp. Nghệ sĩ 22 bài cả năm lọc ra khoảng 11% → đọc theo index (nhảy lung tung trên đĩa) còn chậm hơn đọc tuần tự.
- **Thứ tự lưu trên đĩa quan trọng**: lượt nghe được ghi nối đuôi theo thời gian nên các dòng cùng ngày nằm cạnh nhau → index thời gian rất hiệu quả. Lần đầu sinh dữ liệu với thời gian lộn xộn thì index thời gian không nhanh hơn chút nào.
- **Index trùng lặp**: `idx_play_user (user_id, started_time)` gần như thừa vì khoá chính `(user_id, song_id, started_time)` đã bắt đầu bằng `user_id`. Nó tốn 97 MB và làm chậm việc ghi. Có thể bỏ.
- **Index có giá**: tốn dung lượng (index của `play` nặng hơn cả bảng) và mỗi lần INSERT phải cập nhật thêm từng index.
- **`LIKE '%từ%'` không dùng được B-tree** (không biết chữ đầu để tra). Muốn tìm kiếm nhanh cần index GIN với extension `pg_trgm`.
- **Unique index một phần** (`uq_song_one_main … WHERE credit_role = 'main'`): index không chỉ để tăng tốc, còn để **ép ràng buộc** mà UNIQUE thường không làm được ("duy nhất trong số các dòng main").

### 6.4 Cách trình bày trực tiếp

Mở pgAdmin → chọn DB `music_platform_idx` → mở [`database/bench/02_demo.sql`](../../database/bench/02_demo.sql), chạy từng khối:
```sql
EXPLAIN ANALYZE <query>;         -- "Index Scan using idx_play_started", vài ms
BEGIN;
DROP INDEX idx_play_started;
EXPLAIN ANALYZE <query>;         -- "Seq Scan on play", chậm hơn nhiều
ROLLBACK;                        -- index quay lại ngay
```
Đọc kết quả: dòng có chữ **Index Scan** hay **Seq Scan**, và **Execution Time** ở cuối. Chạy mỗi câu 2 lần, lấy lần sau.

---

## 7. Các câu SQL trong phần việc của Hoàng Anh

Code dùng Spring Data JPA: nhiều câu truy vấn được **sinh từ tên hàm** (ví dụ `countByArtistId`). Dưới đây là SQL tương đương để giải thích.

### 7.1 Đăng ký, đăng nhập, tài khoản (`auth`, `user`)

```sql
-- Đăng ký: kiểm tra trùng (Rule 2), không phân biệt hoa thường
SELECT 1 FROM app_user WHERE upper(username) = upper(:username) LIMIT 1;
SELECT 1 FROM app_user WHERE upper(email)    = upper(:email)    LIMIT 1;
INSERT INTO app_user (username, email, password_hash, role)
VALUES (:username, :email, :bcryptHash, 'listener');      -- tài khoản mới luôn là listener

-- Đăng nhập bằng username hoặc email (có '@' thì là email)
SELECT * FROM app_user WHERE upper(username) = upper(:key);
-- rồi so mật khẩu trong Java: BCrypt.matches(password, password_hash)

-- Đổi username: trùng với người KHÁC mới báo lỗi
SELECT 1 FROM app_user WHERE upper(username) = upper(:new) AND user_id <> :me LIMIT 1;
```
- Vì sao không `WHERE password_hash = hash(:password)`: BCrypt có **salt ngẫu nhiên** trong mỗi chuỗi băm, băm lại cùng mật khẩu ra chuỗi khác. Phải lấy dòng ra rồi `matches`.

### 7.2 Thư viện (`library`)

```sql
-- Playlist của tôi, mới tạo trước                       (dùng idx_playlist_user)
SELECT * FROM playlist WHERE user_id = :me ORDER BY created_time DESC, playlist_id DESC;

-- Playlist public của một người khác
SELECT * FROM playlist WHERE user_id = :u AND is_public = TRUE ORDER BY created_time DESC, playlist_id DESC;

-- Các bài trong playlist theo thứ tự                     (dùng PK (playlist_id, song_id))
SELECT * FROM playlist_song WHERE playlist_id = :p ORDER BY position;
```

**Thêm bài vào playlist (Rule 16), trong một transaction:**
```sql
SELECT * FROM playlist WHERE playlist_id = :p FOR UPDATE;    -- khoá dòng playlist
SELECT 1 FROM playlist_song WHERE playlist_id = :p AND song_id = :s;   -- đã có → 409
SELECT COALESCE(MAX(position), 0) FROM playlist_song WHERE playlist_id = :p;
INSERT INTO playlist_song (playlist_id, song_id, added_time, position) VALUES (:p, :s, now(), :max + 1);
```
- **Vì sao `FOR UPDATE`**: hai request thêm bài cùng lúc sẽ cùng đọc `MAX(position) = 5` và cùng chèn vị trí 6 → vi phạm unique. Khoá dòng playlist bắt request thứ hai **chờ** request thứ nhất xong. Đây là khoá bi quan (pessimistic lock, `@Lock(PESSIMISTIC_WRITE)`).

**Xoá bài khỏi playlist, dồn vị trí:**
```sql
DELETE FROM playlist_song WHERE playlist_id = :p AND song_id = :s;      -- bài ở vị trí 3
UPDATE playlist_song SET position = position - 1
WHERE playlist_id = :p AND position > 3;                                 -- 4→3, 5→4, ...
```
- Câu UPDATE có thể tạm thời tạo hai dòng cùng vị trí (tuỳ thứ tự PostgreSQL cập nhật) → nhờ `uq_playlist_position` **hoãn tới COMMIT** nên không lỗi.

**Đổi thứ tự** (kéo thả): ghi lại `position = 1..n` cho mọi dòng trong một transaction; ràng buộc hoãn cho phép trạng thái giữa chừng bị trùng.

**Bài đã thích, follow:**
```sql
-- Danh sách bài đã thích, mới thích trước                  (PK (user_id, song_id))
SELECT * FROM liked_song WHERE user_id = :me ORDER BY liked_time DESC, song_id DESC;

-- Trong các bài đang hiện trên màn hình, bài nào tôi đã thích (để tô trái tim)
SELECT song_id FROM liked_song WHERE user_id = :me AND song_id IN (:ids);

-- Thích (idempotent: đã thích thì thôi)
SELECT 1 FROM liked_song WHERE user_id = :me AND song_id = :s;
INSERT INTO liked_song (user_id, song_id, liked_time) VALUES (:me, :s, now());
-- Bỏ thích
DELETE FROM liked_song WHERE user_id = :me AND song_id = :s;

-- Số follower của nghệ sĩ                                  (dùng idx_follow_artist)
SELECT COUNT(*) FROM follow WHERE artist_id = :a;
-- Nghệ sĩ tôi đang theo dõi, mới follow trước               (PK (user_id, artist_id))
SELECT * FROM follow WHERE user_id = :me ORDER BY followed_time DESC, artist_id DESC;
-- Unfollow (Rule 18: xoá dòng)
DELETE FROM follow WHERE user_id = :me AND artist_id = :a;
```
- **Ẩn bài/nghệ sĩ bị gỡ (Rule 28)**: thư viện lấy thông tin bài qua `CatalogQueryApi.findSongs` của Linh, hàm này chỉ trả bài `removed_by IS NULL` (và album, artist chưa bị gỡ). Dòng `playlist_song` của bài bị gỡ **vẫn giữ** trong DB (khôi phục là hiện lại), chỉ không trả về cho người dùng.

### 7.3 Kiểm duyệt của admin (`admin` → `catalog`)

```sql
-- Gỡ bài (Rule 28): chỉ ghi nếu CHƯA bị gỡ, giữ nguyên admin gỡ đầu tiên
UPDATE song SET removed_by = :adminId WHERE song_id = :id AND removed_by IS NULL;
-- trigger song_removed_by_is_admin kiểm tra :adminId là admin

-- Khôi phục
UPDATE song SET removed_by = NULL WHERE song_id = :id;

-- Danh sách cho admin, lọc "đang hiện" / "đã gỡ"
SELECT * FROM song s
WHERE s.title ILIKE '%' || :q || '%'
  AND ((:withRemoved AND s.removed_by IS NOT NULL) OR (:withActive AND s.removed_by IS NULL));

-- Xoá thể loại (Rule 11)
SELECT 1 FROM song_genre WHERE genre_id = :g LIMIT 1;     -- còn bài dùng → 409 GENRE_IN_USE
DELETE FROM genre WHERE genre_id = :g;                    -- FK ON DELETE RESTRICT là lớp chặn cuối
```
- **Vì sao `AND removed_by IS NULL`** khi gỡ: hai admin gỡ cùng lúc thì chỉ người đầu được ghi; gỡ lại một bài đã gỡ không đổi người gỡ.
- **Vì sao vừa kiểm tra trong code vừa có `RESTRICT`**: kiểm tra trong code để trả lỗi dễ hiểu (409); `RESTRICT` chặn trường hợp hiếm là có người vừa gán thể loại đó cho một bài, đúng lúc admin bấm xoá.

### 7.4 Truy vấn listener lọc bài bị gỡ (mẫu cô hay hỏi)

```sql
-- Bài mới phát hành cho listener                          (dùng idx_song_uploaded)
SELECT s.song_id, s.title, s.uploaded_time
FROM song s
JOIN song_artist sa ON sa.song_id = s.song_id AND sa.credit_role = 'main'
JOIN artist a ON a.artist_id = sa.artist_id
LEFT JOIN album al ON al.album_id = s.album_id
WHERE s.removed_by IS NULL
  AND a.removed_by IS NULL
  AND (s.album_id IS NULL OR al.removed_by IS NULL)
ORDER BY s.uploaded_time DESC
LIMIT 20;
```

### 7.5 Vài truy vấn thống kê (phần Tuấn Anh, nên biết đọc)

```sql
-- Số stream mỗi ngày trong 7 ngày (dashboard admin)          (idx_play_started)
SELECT TO_CHAR(started_time, 'YYYY-MM-DD') AS date, COUNT(*) AS streams
FROM play
WHERE second_listened >= 15
  AND started_time >= current_date - 7 AND started_time < current_date + 1
GROUP BY 1 ORDER BY 1;

-- Top 10 bài theo ngày, với tie-breaker Rule 23
SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener,
       SUM(p.second_listened) AS total_listening_time, MAX(p.started_time) AS reached_time
FROM play p JOIN song s ON s.song_id = p.song_id
WHERE p.second_listened >= 15 AND s.removed_by IS NULL
  AND p.started_time >= :from AND p.started_time < :to
GROUP BY p.song_id
ORDER BY total_stream DESC, distinct_listener DESC, reached_time ASC, p.song_id ASC
LIMIT 10;

-- Monthly listeners của một nghệ sĩ (Rule 25), stream bài collab tính cho mọi artist (Rule 22)
SELECT COUNT(DISTINCT p.user_id)
FROM play p JOIN song_artist sa ON sa.song_id = p.song_id
WHERE sa.artist_id = :a AND p.second_listened >= 15
  AND p.started_time >= now() - interval '30 days';
```

---

## 8. Dữ liệu demo (seed)

`database/seed.sql` chỉ chứa 4 dòng `\ir` theo **thứ tự khoá ngoại**: users → catalog → library → plays.

| File | Owner | Nội dung | Cách sinh |
|---|---|---|---|
| `10_users.sql` | Hoàng Anh | 77 tài khoản: 1 admin, mai, tung (artist), minh (listener), và mỗi nghệ sĩ Deezer một tài khoản | `tools/seed/SeedGenerator.java` đọc dữ liệu Deezer; mật khẩu `password123` băm BCrypt |
| `20_catalog.sql` | Hoàng Anh | 23 thể loại, 75 nghệ sĩ, 54 album, 177 bài, 244 dòng song_artist, 228 dòng song_genre | Cùng generator; **cả file trong một transaction** để trigger hoãn kiểm Rule 5, 9 lúc COMMIT |
| `30_library.sql` | Hoàng Anh | 515 follow, 769 bài đã thích, 10 playlist, 90 dòng playlist_song | SQL thuần trên catalog có sẵn |
| `40_plays.sql` | Tuấn Anh | ~20.000 lượt nghe trong 60 ngày, ~70% là stream | SQL thuần |

**Điểm hay của `30_library.sql`:**
- **Không gõ cứng id**: chọn dòng bằng công thức trên id, ví dụ follow khi `(user_id * 7 + artist_id * 3) % 11 = 0`. Chạy lại bao nhiêu lần cũng ra **đúng một kết quả** (tất định), mà vẫn trông "ngẫu nhiên".
- **Thời gian rải trong 60 ngày** (`now() - make_interval(days => … % 60)`) để dashboard có follower mới trong 7 và 30 ngày.
- Chỉ listener có thư viện (admin không có), bỏ qua bài/nghệ sĩ đã gỡ, `ON CONFLICT DO NOTHING` để không trùng khoá.
- **Đẩy sequence** sau khi chèn id cố định (`setval`), nếu không lần INSERT tiếp theo của ứng dụng sẽ lấy lại id 1 và trùng khoá.

---

## 9. Bảo mật và mấy quyết định kỹ thuật khác

- **BCrypt** (Rule 3): hàm băm chậm có chủ đích, có salt riêng cho từng mật khẩu → hai người cùng mật khẩu vẫn ra chuỗi băm khác, chống tra bảng băm sẵn (rainbow table).
- **JWT không trạng thái** (ADR 0003): đăng nhập xong server ký một token HS256 chứa `sub = user_id`, `username`, `role`, hạn 24 giờ. Mỗi request gửi `Authorization: Bearer <token>`; server kiểm chữ ký, không cần bảng session. Đổi lại, đăng xuất chỉ là xoá token ở trình duyệt.
- **Phân quyền 3 lớp**: (1) URL `/api/admin/**` yêu cầu role admin; (2) service kiểm quyền sở hữu (chỉ chủ playlist được sửa, không phải chủ thì 403; playlist private của người khác trả **404** để không lộ là có tồn tại); (3) DB (trigger, ràng buộc).
- **`proxy.ts`** ở frontend chỉ để điều hướng cho tiện (chưa đăng nhập thì về trang login); quyền thật luôn do backend kiểm tra.
- **Lỗi lệch 7 tiếng (PR #29)**: cấu hình cũ `hibernate.jdbc.time_zone = UTC` làm Hibernate đổi giờ Việt Nam sang UTC khi ghi vào cột `TIMESTAMP` (không múi giờ), trong khi seed và các truy vấn SQL thuần dùng giờ Việt Nam. Bỏ cấu hình đó thì mọi nơi cùng dùng giờ Việt Nam; có test hồi quy ghi 10:00 phải đọc lại đúng 10:00.

---

## 10. Bộ câu hỏi bảo vệ và cách trả lời

### A. ERD

**1. Tại sao Play là quan hệ mà không phải thực thể?**
> Lượt nghe chỉ là sự kiện "listener nghe bài lúc nào, bao lâu". Nó không có định danh nghiệp vụ, không ai tìm lượt nghe theo mã, không tham gia quan hệ nào khác. Nên em mô hình là quan hệ M:N Plays có thuộc tính `started_time`, `second_listened`.

**2. Quan hệ M:N thì khoá là 2 khoá ngoại, vậy nghe lại một bài thì sao?**
> Em thêm `started_time` vào khoá chính: `(user_id, song_id, started_time)`. Cùng một người không thể bắt đầu nghe cùng một bài hai lần ở cùng một thời điểm, nên ba cột này luôn phân biệt được từng lượt.

**3. Sao không giữ `play_id` cho đơn giản?**
> `play_id` là khoá giả không mang nghĩa: không bảng nào tham chiếu tới lượt nghe, không ai tra theo mã. Khoá 3 cột lại có lợi: chặn được việc ghi trùng một lượt nghe khi client gửi lại. Nếu sau này có bảng cần trỏ tới một lượt nghe thì lúc đó mới cần `play_id`.

**4. Quan hệ Removes sao không thành bảng?**
> Removes là 1:N (một admin gỡ nhiều item, mỗi item do một admin gỡ). Quy tắc ánh xạ 1:N là đặt khoá ngoại ở phía N, nên em thêm `removed_by` vào song, album, artist. Chỉ M:N mới cần bảng riêng.

**5. Sao không có `is_removed`?**
> Nó suy ra được từ `removed_by IS NOT NULL`. Lưu thêm là dư thừa và có thể bị lệch (`is_removed = true` mà `removed_by` NULL).

**6. Thuộc tính trên quan hệ 1:N có được không? Sao bỏ `removed_time`?**
> Được, khi ánh xạ thì thuộc tính đó cũng chuyển về phía N. Nhóm bỏ `removed_time` vì nghiệp vụ chỉ cần biết ai gỡ, không cần lúc nào (ADR 0006).

**7. Sao `removed_by` không vẽ trên ERD?**
> Vì nó là khoá ngoại, tức chính là quan hệ Removes đã vẽ bằng hình thoi. ERD không vẽ khoá ngoại; khoá ngoại chỉ xuất hiện khi ánh xạ sang lược đồ.

**8. User–Listener–Admin là chuyên biệt hoá loại gì?**
> Rời nhau (chữ d) và toàn phần (đường đôi): mỗi tài khoản là đúng một trong hai, không có loại khác. Xác định bằng thuộc tính `role`.

**9. Listener–Artist?**
> Chuyên biệt hoá bộ phận một lớp con: listener có thể có hoặc không có hồ sơ artist. Admin không thể là artist (Rule 1).

**10. Tại sao không tách Listener và Admin thành 2 bảng?**
> Hai lớp con không có thuộc tính riêng nào. Tách ra chỉ được hai bảng chỉ có cột khoá, và lần đăng nhập nào cũng phải JOIN. Dùng một bảng với cột `role` (cách 8C), `CHECK` đảm bảo rời nhau, `NOT NULL` đảm bảo toàn phần.

**11. Vậy nếu cô bắt tách (8B, chỉ bảng listener và admin)?**
> Làm được vì User toàn phần và rời nhau, nhưng username và email phải duy nhất trên **cả hai bảng**, UNIQUE không làm được, phải viết trigger; đăng nhập phải tìm ở cả hai bảng; các bảng tham chiếu phải chọn trỏ tới bảng nào. Phức tạp hơn mà không được lợi gì vì không có thuộc tính riêng.

**12. Sao Artist lại có bảng riêng?**
> Artist có thuộc tính riêng (`artist_name`, `removed_by`) và chỉ một phần listener là artist. Gộp vào `app_user` thì phần lớn dòng sẽ NULL ở các cột này. Khoá `artist_id` vừa là khoá chính vừa là khoá ngoại tới `app_user`, nên mỗi tài khoản có tối đa một hồ sơ artist (Rule 4).

**13. Đường đôi ở Song–Performs nghĩa là gì?**
> Song tham gia toàn phần: bài nào cũng phải có ít nhất một artist (Rule 8). Tương tự Song–BelongsTo (ít nhất một thể loại), Album–Owns, Playlist–Creates.

**14. Sao Album–Song là bộ phận cả hai phía?**
> Album có thể chưa có bài; bài có thể không thuộc album nào (single, Rule 6). Nên `song.album_id` cho phép NULL.

**15. Thuộc tính dẫn xuất là gì, có những cái nào?**
> Thuộc tính tính được từ dữ liệu khác, vẽ ellipse nét đứt, không lưu: `is_stream` (`second_listened ≥ 15`) và `rank_change` (so `chart_rank` với `previous_rank`).

**16. Chart sao phải lưu, không tính lại mỗi lần?**
> Chart là ảnh chụp mỗi ngày lúc 00:00 (Rule 21): cần giữ chart cũ để so thứ hạng với hôm trước (`previous_rank`, Rule 24) và để không phải gom hàng triệu lượt nghe mỗi lần ai mở trang chart.

### B. Lược đồ và ràng buộc

**17. Khoá chính của `playlist_song`? Sao lại có thêm UNIQUE (playlist_id, position)?**
> PK `(playlist_id, song_id)` chặn một bài xuất hiện hai lần (Rule 16). UNIQUE `(playlist_id, position)` chặn hai bài cùng vị trí.

**18. `DEFERRABLE INITIALLY DEFERRED` để làm gì?**
> Hoãn kiểm tra ràng buộc tới lúc COMMIT. Khi đổi chỗ hai bài, giữa chừng có lúc hai dòng cùng vị trí; nếu kiểm tra ngay từng dòng thì lỗi. Hoãn thì chỉ trạng thái cuối phải hợp lệ.

**19. Làm sao đảm bảo mỗi bài đúng một main artist?**
> Hai lớp: unique index một phần `uq_song_one_main ON song_artist(song_id) WHERE credit_role = 'main'` chặn **nhiều hơn một** main; trigger hoãn `trg_song_complete` chặn **không có** main lúc COMMIT.

**20. Không xoá được thể loại đang dùng làm thế nào?**
> Khoá ngoại `song_genre.genre_id … ON DELETE RESTRICT`: còn dòng song_genre trỏ tới thì DELETE genre bị từ chối. Ứng dụng kiểm tra trước để trả lỗi 409 dễ hiểu.

**21. Xoá một user thì sao?**
> Khoá ngoại `ON DELETE CASCADE` xoá theo hồ sơ artist, follow, bài đã thích, playlist, lượt nghe, vị trí trên chart listener của người đó. Riêng người đã có album hoặc bài thì DB **chặn** (khoá ngoại từ `album`, `song_artist` không có `CASCADE`), vì bài và album là catalogue chung, còn lượt nghe và chart của người khác. Muốn ẩn họ thì admin gỡ hồ sơ artist (`removed_by`).

**22. Sao không xoá bài mà chỉ "gỡ"?**
> Lượt nghe, chart cũ, playlist của người khác vẫn tham chiếu tới bài. Xoá thật thì hoặc bị khoá ngoại chặn, hoặc làm sai thống kê cũ. Gỡ = gán `removed_by`, bài ẩn với listener nhưng dữ liệu cũ vẫn đúng, và khôi phục được.

**23. Username unique có phân biệt hoa thường không?**
> UNIQUE của PostgreSQL có phân biệt. Ứng dụng kiểm tra không phân biệt hoa thường trước khi lưu. Muốn DB tự chặn luôn thì thêm `CREATE UNIQUE INDEX ON app_user (lower(username))`; đây là điểm em có thể cải tiến.

**24. Tại sao `GENERATED BY DEFAULT AS IDENTITY` mà không phải `SERIAL`?**
> Identity là cú pháp chuẩn SQL, gắn liền với cột. "BY DEFAULT" cho phép seed chèn id cố định (admin = 1, …), sau đó đẩy sequence lên bằng `setval` để ứng dụng chèn tiếp không trùng.

**25. Bảng nào ở dạng chuẩn nào?**
> Các bảng đều ở **BCNF**: mọi phụ thuộc hàm đều có vế trái là siêu khoá. Ví dụ `play`: `(user_id, song_id, started_time) → second_listened`, không có phụ thuộc nào khác. Không lưu thuộc tính dẫn xuất (is_stream, rank_change, is_removed) nên không có phụ thuộc bắc cầu. Riêng bảng chart_* có lưu các con số tổng hợp (total_stream, …) là **có chủ đích**: đó là ảnh chụp tại thời điểm tạo chart, không phải phụ thuộc có thể tính lại (lượt nghe sau này không làm đổi chart cũ).

### C. Trigger

**26. Tại sao dùng trigger mà không dùng CHECK?**
> CHECK chỉ nhìn được các cột của chính dòng đó. Rule cần đọc bảng khác (vai trò người dùng, độ dài bài, loại chart) thì phải dùng trigger.

**27. Kể tên các trigger.**
> 6 hàm: chủ artist phải là listener; người gỡ phải là admin (3 bảng); admin không được có hồ sơ artist; lượt nghe không quá độ dài bài; chart_x chỉ trỏ tới chart đúng loại (3 bảng); bài phải có đủ main artist và thể loại (trigger hoãn, kiểm lúc COMMIT, 3 bảng). Tổng 12 trigger.

**28. Trigger hoãn (deferred) là gì, sao cần?**
> Chạy lúc COMMIT thay vì ngay. Cần vì phải chèn bài trước rồi mới chèn artist và thể loại của bài; nếu kiểm tra ngay lúc chèn bài thì bài chưa có artist nên luôn lỗi.

**29. Ứng dụng đã kiểm tra rồi sao còn trigger?**
> Ứng dụng kiểm tra để trả lỗi dễ hiểu; trigger là lớp cuối ở DB, chặn cả dữ liệu đi đường khác (chạy SQL tay, seed, module khác viết sai). Dữ liệu sai không bao giờ vào được DB (ADR 0002).

**30. BEFORE và AFTER khác gì?**
> BEFORE chạy trước khi ghi dòng, có thể chặn hoặc sửa `NEW`. AFTER chạy sau khi đã ghi, dùng để kiểm tra hoặc ghi bảng khác; constraint trigger hoãn bắt buộc là AFTER.

### D. Index

**31. Em đánh index ở đâu, vì sao?**
> Chủ yếu ở bảng `play` vì đây là bảng lớn nhất và mọi thống kê đều đọc nó: `started_time` cho dashboard và chart theo khoảng thời gian, `(song_id, started_time)` cho analytics của nghệ sĩ. Còn lại là index cho các khoá ngoại hay dùng để lọc (`album.artist_id`, `song.album_id`, `playlist.user_id`) và chiều ngược của khoá chính ghép (`song_artist.artist_id`, `follow.artist_id`).

**32. Chứng minh index có tác dụng?**
> Em dựng DB thử nghiệm 3 triệu lượt nghe, chạy `EXPLAIN ANALYZE` từng câu SQL thật khi có và khi bỏ index (bỏ trong transaction rồi ROLLBACK). Chart theo ngày từ 130 ms còn 6 ms; analytics nghệ sĩ từ 217 ms còn 19 ms. (Mở `02_demo.sql` chạy trực tiếp.)

**33. Sao DB demo không thấy index chạy?**
> Vì chỉ 20.000 dòng, quét thẳng cả bảng còn rẻ hơn đọc index rồi nhảy tới từng dòng. Planner của PostgreSQL tự chọn cách rẻ hơn.

**34. Index có nhược điểm gì?**
> Tốn dung lượng (index của bảng play nặng hơn cả bảng) và làm chậm INSERT/UPDATE vì phải cập nhật từng index (chèn 200.000 dòng chậm hơn khoảng 10%). Lọc ra nhiều dòng thì index không giúp, có khi còn chậm hơn.

**35. Có index nào thừa không?**
> Có, `idx_play_user (user_id, started_time)`: khoá chính `(user_id, song_id, started_time)` đã bắt đầu bằng `user_id` nên tìm theo user vẫn nhanh. Bỏ nó thì lịch sử nghe chỉ chậm từ 0,09 lên 0,16 ms mà tiết kiệm 97 MB.

**36. Sao khoá chính ghép không thay được index `song_artist(artist_id)`?**
> Index ghép chỉ tìm nhanh theo cột đầu (`song_id`). Tìm theo `artist_id` (cột thứ hai) thì không dùng được, giống danh bạ sắp theo họ không tra nhanh theo tên được.

**37. Thứ tự cột trong index ghép chọn thế nào?**
> Cột so sánh bằng đặt trước, cột so sánh khoảng đặt sau: `(song_id, started_time)` vì lọc `song_id = ?` và `started_time` trong một khoảng.

**38. Tìm kiếm theo tên dùng index được không?**
> `ILIKE '%từ%'` không dùng được B-tree vì không biết chữ đầu. Cần index GIN với `pg_trgm`. Hiện catalogue chỉ 177 bài nên chưa cần.

### E. Phần việc ứng dụng

**39. Hai người thêm bài vào cùng một playlist cùng lúc thì sao?**
> Em khoá dòng playlist (`SELECT … FOR UPDATE`) trước khi tính vị trí mới, nên request thứ hai phải chờ request thứ nhất xong, không bị trùng vị trí.

**40. Mật khẩu lưu thế nào? Sao không so sánh hash trong SQL?**
> Lưu chuỗi băm BCrypt. BCrypt có salt ngẫu nhiên nên băm lại cùng mật khẩu ra chuỗi khác; phải lấy chuỗi băm ra rồi dùng `matches` để so.

**41. Playlist private của người khác thì sao?**
> Trả 404 chứ không phải 403, để người ngoài không biết là playlist đó có tồn tại.

**42. Bài bị gỡ nằm trong playlist của tôi thì sao?**
> Dòng trong `playlist_song` vẫn giữ, nhưng bài không hiện và không tính vào số bài. Admin khôi phục là bài hiện lại đúng chỗ.

---

## 11. Kịch bản SQL chạy trực tiếp trước cô

Chạy trong pgAdmin trên DB `music_platform` (hoặc `music_platform_idx`). **Mỗi khối là một transaction và kết thúc bằng ROLLBACK**, nên không làm hỏng dữ liệu demo. Khối nào cố ý gây lỗi thì lỗi xuất hiện ngay; sau lỗi, chạy `ROLLBACK;` rồi sang khối tiếp.

Tài khoản trong seed: `user_id = 1` là admin, `2` là mai (artist), `4` là minh (listener).

```sql
-- 1) Rule 1: admin không thể có hồ sơ artist        → ERROR: User 1 is not a listener ...
BEGIN;
INSERT INTO artist (artist_id, artist_name) VALUES (1, 'Admin Band');
ROLLBACK;

-- 2) Rule 1 chiều ngược: đổi artist thành admin      → ERROR: User 2 has an artist profile ...
BEGIN;
UPDATE app_user SET role = 'admin' WHERE user_id = 2;
ROLLBACK;

-- 3) Rule 28: người gỡ phải là admin (4 là listener) → ERROR: removed_by (4) must be an admin
BEGIN;
UPDATE song SET removed_by = 4 WHERE song_id = (SELECT min(song_id) FROM song);
ROLLBACK;

-- 4) Rule 28 đúng: admin gỡ rồi khôi phục           → chạy được, listener không còn thấy bài
BEGIN;
UPDATE song SET removed_by = 1 WHERE song_id = (SELECT min(song_id) FROM song) AND removed_by IS NULL;
SELECT song_id, title, removed_by FROM song WHERE song_id = (SELECT min(song_id) FROM song);
ROLLBACK;

-- 5) Lượt nghe dài hơn bài                            → ERROR: second_listened (25) exceeds song duration
BEGIN;
UPDATE song SET duration = 20 WHERE song_id = (SELECT min(song_id) FROM song);
INSERT INTO play (user_id, song_id, started_time, second_listened)
VALUES (4, (SELECT min(song_id) FROM song), now(), 25);
ROLLBACK;

-- 6) Rule 14: cùng người, cùng bài, cùng thời điểm   → ERROR: duplicate key ... "play_pkey"
BEGIN;
INSERT INTO play VALUES (4, (SELECT min(song_id) FROM song), '2026-12-27 10:00', 20);
INSERT INTO play VALUES (4, (SELECT min(song_id) FROM song), '2026-12-27 10:00', 20);
ROLLBACK;

-- 7) Rule 14: nghe lại lúc khác thì được             → 2 dòng
BEGIN;
INSERT INTO play VALUES (4, (SELECT min(song_id) FROM song), '2026-12-27 10:00', 20);
INSERT INTO play VALUES (4, (SELECT min(song_id) FROM song), '2026-12-27 10:05', 20);
SELECT * FROM play WHERE user_id = 4 AND started_time::date = '2026-12-27' AND started_time::time IN ('10:00', '10:05');
ROLLBACK;

-- 8) Rule 9: hai main artist                          → ERROR: duplicate key ... "uq_song_one_main"
BEGIN;
INSERT INTO song_artist (song_id, artist_id, credit_role)
SELECT sa.song_id, a.artist_id, 'main'
FROM song_artist sa CROSS JOIN LATERAL (
    SELECT artist_id FROM artist WHERE artist_id <> sa.artist_id ORDER BY artist_id LIMIT 1) a
WHERE sa.credit_role = 'main' ORDER BY sa.song_id LIMIT 1;
ROLLBACK;

-- 9) Rules 5, 8, 9: bài không có artist, thể loại    → ERROR lúc COMMIT: Song ... must have exactly one main artist
BEGIN;
INSERT INTO song (title, duration, file_url) VALUES ('Bai thu', 20, 'songs/test.mp3');
COMMIT;

-- 10) Rule 11: xoá thể loại đang dùng                 → ERROR: ... violates foreign key constraint ... on table "song_genre"
BEGIN;
DELETE FROM genre WHERE genre_id = (SELECT genre_id FROM song_genre LIMIT 1);
ROLLBACK;

-- 11) Rule 16: thêm một bài hai lần vào playlist      → ERROR: duplicate key ... "playlist_song_pkey"
BEGIN;
INSERT INTO playlist_song (playlist_id, song_id, position)
SELECT playlist_id, song_id, 999 FROM playlist_song LIMIT 1;
ROLLBACK;

-- 12) Ràng buộc hoãn: đổi chỗ bài 1 và 2 trong playlist → chạy được nhờ DEFERRABLE
BEGIN;
UPDATE playlist_song SET position = CASE position WHEN 1 THEN 2 ELSE 1 END
WHERE playlist_id = (SELECT min(playlist_id) FROM playlist_song) AND position IN (1, 2);
SELECT song_id, position FROM playlist_song
WHERE playlist_id = (SELECT min(playlist_id) FROM playlist_song) ORDER BY position LIMIT 3;
ROLLBACK;

-- 13) Chart đúng loại: chart_song trỏ tới chart loại 'artist' → ERROR: Chart ... is not a song chart
BEGIN;
INSERT INTO chart_song (chart_id, song_id, chart_rank, total_stream, distinct_listener, total_listening_time, reached_time)
VALUES ((SELECT chart_id FROM chart WHERE chart_type = 'artist' LIMIT 1), (SELECT min(song_id) FROM song), 1, 1, 1, 15, now());
ROLLBACK;
```

---

## 12. Mẹo nhớ

- **"1:N → khoá ngoại phía N; M:N → bảng riêng."** Removes 1:N → `removed_by`. Plays M:N → bảng `play`.
- **"Nghe lại → thêm thời gian vào khoá."** `(user, song, started_time)`.
- **"Không thuộc tính riêng → gộp một bảng (8C); có thuộc tính riêng → bảng riêng (8A)."** Listener/Admin gộp; Artist tách.
- **"CHECK nhìn một dòng; trigger nhìn bảng khác."**
- **"Chèn cha trước con sau → kiểm lúc COMMIT (deferred)."** Bài + artist + thể loại; đổi chỗ trong playlist.
- **"Index: dữ liệu lớn + lọc ít dòng mới thắng."** 3 triệu dòng: 130 ms → 6 ms. Lọc 10% bảng thì thua.
- **"Index ghép như danh bạ: tra nhanh theo cột đầu."** Vì vậy cần `idx_song_artist_artist`, `idx_follow_artist`; và `idx_play_user` thừa vì PK đã bắt đầu bằng `user_id`.
- **"Dẫn xuất không lưu"**: is_stream, rank_change, is_removed.
- **Số liệu nên nhớ**: 16 bảng; 6 hàm trigger / 12 trigger; 28 rule; demo 77 user, 177 bài, ~20.000 lượt nghe; bench 3,02 triệu lượt nghe.
