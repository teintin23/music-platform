# User stories và tiêu chí chấp nhận

> **[SHARED]** Yêu cầu của [SRS](srs.md) viết lại thành user story theo từng vai trò. Mỗi story ghi FR, Rule, task trong [sprint-plan](../sprints/sprint-plan.md), owner và tiêu chí chấp nhận (AC).
> SRS là nguồn gốc: yêu cầu đổi thì sửa SRS trước, rồi sửa story **trong cùng PR `shared:`**. Bảng [truy vết](#truy-vết) ở cuối đảm bảo mọi FR và mọi rule đều có story.

## Cách viết và truy vết tiêu chí

- **ID cố định.** `US-07-AC4` là tiêu chí 4 của story US-07. Thêm tiêu chí mới vào cuối. Không đánh số lại, không dùng lại ID; tiêu chí bị bỏ thì giữ dòng và ghi *(đã bỏ — lý do, ngày)*.
- **Dạng câu:** *Cho* trạng thái, *khi* hành động, *thì* kết quả quan sát được. Mỗi tiêu chí một hành vi, có số, đơn vị, mã lỗi cụ thể.
- **Trước khi viết**, đi qua 5 trường hợp: chạy đúng · giá trị ở biên và sát biên · bị từ chối · sai vai trò hoặc không phải chủ sở hữu · gửi lặp hoặc gửi cùng lúc. Nêu cả điều **không được xảy ra** ("không có dòng `song` nào được tạo").
- **Số liệu lấy từ** SRS, [business-rules](business-rules.md) và contract [`docs/api/`](../api/README.md). Cần một con số mà các nguồn đó chưa có, hoặc chúng mâu thuẫn → chốt ở nguồn trước (PR `shared:`), rồi mới viết tiêu chí.
- **Test mang ID.** Backend: thêm `@DisplayName` có ID, giữ tên method theo quy ước rule ở [backend.md §5](../conventions/backend.md#5-test):

  ```java
  @Test
  @DisplayName("US-07-AC4 thêm bài đã có trong playlist trả 409 (Rule 16)")
  void addSong_duplicate_returns409_rule16() { ... }
  ```

  Chỉ gắn ID khi test kiểm đúng kết quả của tiêu chí. Tiêu chí chỉ kiểm được trên giao diện (frontend chưa có test runner) → ghi bước kiểm tra thủ công trong mô tả PR và [checklist tích hợp](../sprints/sprint-plan.md#7-checklist-integration-chạy-mỗi-tối-2100-và-trước-demo).
- **PR và issue** ghi ID task và các AC mà PR giao (template PR đã có mục này).

Liệt kê các AC chưa có test nào mang ID (Git Bash):

```bash
ids='US-[0-9]{2}-AC[0-9]+'
comm -23 <(grep -oE "^- \*\*$ids" docs/spec/user-stories.md | grep -oE "$ids" | sort -u) \
         <(git grep -hoE "$ids" -- 'backend/src/test/**' | sort -u)
```

Đổi `-23` thành `-13` để thấy ID có trong test nhưng không còn trong file này.

## Mục lục

| Epic | Story | Vai trò | Owner |
|---|---|---|---|
| E1 Tài khoản | [US-01](#us-01-đăng-ký-đăng-nhập-đăng-xuất) · [US-02](#us-02-quản-lý-tài-khoản) · [US-03](#us-03-trở-thành-artist) | Mọi người | Hoàng Anh, Linh |
| E2 Artist workspace | [US-04](#us-04-upload-bài-hát) · [US-13](#us-13-quản-lý-bài-và-album-của-mình) | Artist | Linh |
| E3 Khám phá | [US-05](#us-05-bài-mới-phát-hành-và-genre) · [US-10](#us-10-trang-artist-album-genre) · [US-11](#us-11-tìm-kiếm) | Khách, Listener | Linh |
| E4 Phát nhạc | [US-06](#us-06-phát-nhạc-và-ghi-lượt-nghe) | Listener | Tuấn Anh |
| E5 Thư viện | [US-07](#us-07-playlist) · [US-08](#us-08-liked-songs) · [US-09](#us-09-follow-artist) | Listener | Hoàng Anh |
| E6 Chart và thống kê | [US-14](#us-14-chart-hằng-ngày) · [US-15](#us-15-thống-kê-cá-nhân) · [US-16](#us-16-artist-analytics) | Mọi người, Artist | Tuấn Anh |
| E7 Quản trị | [US-12](#us-12-kiểm-duyệt-catalogue) · [US-17](#us-17-dashboard-nền-tảng) | Admin | Hoàng Anh, Tuấn Anh |

Ưu tiên: **M** bắt buộc · **S** nên có (theo FR trong SRS).

---

## E1 Tài khoản

### US-01 Đăng ký, đăng nhập, đăng xuất

**Là** khách, **tôi muốn** tạo tài khoản và đăng nhập, **để** nghe nhạc và lưu thư viện của riêng mình.

`M` · FR-ACC-01, 02, 03, 07 · Rule 2, 3 · S1-HA-03, S1-HA-04 · Hoàng Anh · `/register`, `/login`

- **US-01-AC1** Cho username chưa dùng (3–50 ký tự `[a-zA-Z0-9_.]`), email hợp lệ ≤ 100 ký tự, mật khẩu ≥ 8 ký tự, khi đăng ký, thì nhận 201 kèm token, tài khoản có `role = listener`, trình duyệt được đăng nhập và chuyển về `/`.
- **US-01-AC2** Cho username đã tồn tại (không phân biệt hoa thường), khi đăng ký, thì nhận 409 `USERNAME_TAKEN` và không có tài khoản mới (Rule 2).
- **US-01-AC3** Cho email đã tồn tại, khi đăng ký, thì nhận 409 `EMAIL_TAKEN` và không có tài khoản mới (Rule 2).
- **US-01-AC4** Cho một lần đăng ký thành công, khi đọc `app_user.password_hash`, thì đó là hash BCrypt (`$2a$`), không chứa mật khẩu gốc (Rule 3).
- **US-01-AC5** Cho tài khoản tồn tại, khi đăng nhập bằng username **hoặc** email và đúng mật khẩu, thì nhận 200 với token và `MeResponse` (có `role`, `artistId`).
- **US-01-AC6** Cho mật khẩu sai **hoặc** username/email không tồn tại, khi đăng nhập, thì nhận cùng một lỗi 401 `BAD_CREDENTIALS`, không có token.
- **US-01-AC7** Cho đã đăng nhập, khi đăng xuất, thì token trong localStorage và cookie `mp_token` bị xoá; mở `/library` sau đó bị chuyển `/login`.
- **US-01-AC8** Cho chưa đăng nhập, khi mở `/library/*`, `/account`, `/studio/*`, `/admin/*`, thì bị chuyển `/login?next=<đường dẫn>`; `/playlists/*` vẫn mở được (Rule 15).
- **US-01-AC9** Cho request không có token tới API cần đăng nhập, thì nhận 401 dạng `ErrorResponse`; listener gọi `/api/admin/**` thì nhận 403.

### US-02 Quản lý tài khoản

**Là** người dùng đã đăng nhập, **tôi muốn** đổi username, email và mật khẩu, **để** thông tin tài khoản luôn đúng và an toàn.

`M` · FR-ACC-06 · Rule 2, 3 · S1-HA-03 (API), S2-HA-04 (UI) · Hoàng Anh · `/account`

- **US-02-AC1** Cho username/email mới chưa ai dùng, khi lưu, thì `GET /api/users/me` trả giá trị mới và token đang dùng vẫn hợp lệ.
- **US-02-AC2** Cho username hoặc email đã thuộc người khác, khi lưu, thì nhận 409 `USERNAME_TAKEN`/`EMAIL_TAKEN` và thông tin không đổi (Rule 2).
- **US-02-AC3** Cho đúng mật khẩu hiện tại và mật khẩu mới ≥ 8 ký tự, khi đổi, thì nhận 204; đăng nhập bằng mật khẩu mới được, bằng mật khẩu cũ bị 401.
- **US-02-AC4** Cho mật khẩu hiện tại sai, khi đổi, thì nhận 401 `BAD_CREDENTIALS` và mật khẩu không đổi.
- **US-02-AC5** Cho bất kỳ request nào tới `/api/users/me`, thì `id` và `role` không đổi được qua API này.
- **US-02-AC6** Cho lỗi 409/401, khi gửi form trên `/account`, thì thông báo lỗi hiện ngay dưới form tương ứng.

### US-03 Trở thành artist

**Là** listener, **tôi muốn** tạo artist profile từ chính tài khoản đang dùng, **để** đăng nhạc của mình mà không cần tài khoản thứ hai.

`M` · FR-ACC-04, 05 · Rule 1, 4 · S1-L-04, S1-L-05 · Linh · `/studio`

- **US-03-AC1** Cho listener chưa có profile, khi gửi `POST /api/studio/profile` với `artistName` 1–100 ký tự, thì nhận 201; dòng `artist` có `artist_id` bằng `user_id`; `GET /api/users/me` trả `artistId` bằng id của mình (Rule 4).
- **US-03-AC2** Cho đã có artist profile, khi tạo lần nữa, thì nhận 409 `ALREADY_ARTIST` và vẫn chỉ có 1 profile (Rule 4).
- **US-03-AC3** Cho tài khoản admin, khi tạo profile, thì nhận 403 `ADMIN_CANNOT_BE_ARTIST` và không có dòng `artist` nào (Rule 1).
- **US-03-AC4** Cho listener chưa là artist, khi gọi API studio khác (vd `GET /api/studio/songs`), thì nhận 403 `NOT_AN_ARTIST`.
- **US-03-AC5** Cho listener mở `/studio`, thì thấy form "Trở thành artist"; tạo xong thì vào được workspace ngay, không phải đăng nhập lại.

---

## E2 Artist workspace

### US-04 Upload bài hát

**Là** artist, **tôi muốn** đăng một bài 15–30 giây với genre, album và người cộng tác, **để** listener nghe được ngay.

`M` · FR-STU-01 · Rule 5, 6, 7, 8, 9, 10 · S1-L-04, S1-L-05 · Linh · `/studio/songs`

- **US-04-AC1** Cho file `audio/mpeg` ≤ 10 MB dài 15–30 giây, tên 1–150 ký tự và ≥ 1 genre, khi upload, thì nhận 201 `SongDetail`; người upload là `main` artist; bài đứng đầu `GET /api/catalog/songs/newest` (Rule 9, 10).
- **US-04-AC2** Cho thời lượng 14 hoặc 31 giây, khi upload, thì nhận 400 `DURATION_OUT_OF_RANGE` và không có dòng `song` nào; 15 và 30 giây được chấp nhận.
- **US-04-AC3** Cho file không phải `audio/mpeg` hoặc > 10 MB, khi upload, thì nhận 400 `INVALID_AUDIO`.
- **US-04-AC4** Cho `genreIds` rỗng, khi upload, thì nhận 400 `GENRE_REQUIRED` (Rule 5).
- **US-04-AC5** Cho `featuredArtistIds` gồm 1 artist khác, khi upload, thì bài có đúng 1 credit `main` (người upload) và 1 credit `featured` (Rule 8, 9).
- **US-04-AC6** Cho `albumId` thuộc artist khác, khi upload, thì nhận 403; cho `albumId = null`, thì bài là single (Rule 6, 7).
- **US-04-AC7** Cho lỗi DB sau khi file đã lên storage, khi upload, thì object vừa lưu bị xoá và không có dòng `song` nào.
- **US-04-AC8** Cho file ngoài 15–30 giây hoặc chưa chọn genre, khi bấm upload trên form, thì FE chặn và báo lỗi, không gửi request.

### US-13 Quản lý bài và album của mình

**Là** artist, **tôi muốn** tạo album, sửa bài và xem số stream từng bài, **để** quản lý catalogue của mình.

`M` · FR-STU-02, 03, 04, 05 · Rule 5, 6, 7, 9, 13 · S1-L-05, S2-L-03, S3-L-01 · Linh · `/studio/songs`, `/studio/albums`

- **US-13-AC1** Cho tên album và ảnh bìa tuỳ chọn, khi tạo, thì nhận 201 và album có trong `GET /api/studio/albums` (Rule 7).
- **US-13-AC2** Cho album của artist khác, khi sửa, thì nhận 403 và album không đổi.
- **US-13-AC3** Cho bài mình là `main`, khi sửa tên, genre, album hoặc featured, thì thay đổi được lưu; `genreIds` rỗng → 400 `GENRE_REQUIRED` (Rule 5).
- **US-13-AC4** Cho bài mình chỉ là `featured`, khi sửa, thì nhận 403 (Rule 9).
- **US-13-AC5** Cho bài có 3 play ≥ 15 s và 2 play < 15 s, khi xem `GET /api/studio/songs`, thì `streamCount = 3`; danh sách gồm cả bài mình là featured (Rule 13).
- **US-13-AC6** Cho artist đổi nghệ danh hoặc avatar (ảnh ≤ 2 MB), khi lưu, thì trang artist hiện thông tin mới. *(S)*

---

## E3 Khám phá

### US-05 Bài mới phát hành và genre

**Là** listener, **tôi muốn** thấy bài mới nhất và duyệt theo genre, **để** tìm nhạc mà không cần gõ tìm kiếm.

`M` · FR-DIS-02, 03 · Rule 5, 10, 28 · S1-L-02, S1-L-05 · Linh · `/`

- **US-05-AC1** Cho catalogue có bài, khi gọi `GET /api/catalog/songs/newest`, thì bài xếp theo `uploaded_time` giảm dần, mặc định 20 bài/trang (Rule 10).
- **US-05-AC2** Cho bài đã bị gỡ, bài thuộc album đã bị gỡ, hoặc bài có main artist đã bị gỡ, thì bài đó không có trong newest, genre, search, và `GET /api/catalog/songs/{id}` trả 404 (Rule 28).
- **US-05-AC3** Cho danh sách genre, khi gọi `GET /api/catalog/genres`, thì nhận mọi genre theo tên kèm `songCount`.
- **US-05-AC4** Cho trang chủ, thì hiện 20 bài mới nhất và danh sách genre; bấm một bài thì phát với queue là danh sách đang hiện.

### US-10 Trang artist, album, genre

**Là** listener, **tôi muốn** mở trang artist, album và genre, **để** nghe trọn bộ sưu tập liên quan.

`M` · FR-DIS-03, 04, 05 · Rule 6, 7, 22, 28 · S2-L-01 · Linh · `/artists/[id]`, `/albums/[id]`, `/genres/[id]`

- **US-10-AC1** Cho artist chưa bị gỡ, khi mở trang, thì thấy avatar, nghệ danh, số follower kèm nút Follow, album (mới nhất trước), single, và "Appears on" (bài mình là featured).
- **US-10-AC2** Cho album, khi mở trang, thì thấy danh sách bài; bấm phát thì cả album thành queue theo thứ tự.
- **US-10-AC3** Cho genre có hơn 20 bài, khi mở trang, thì kết quả được phân trang.
- **US-10-AC4** Cho artist hoặc album đã bị gỡ, khi mở trang, thì hiện trang 404 (Rule 28).
- **US-10-AC5** Cho `GET /api/catalog/artists`, thì danh sách artist xếp theo tên, có phân trang.

### US-11 Tìm kiếm

**Là** listener, **tôi muốn** gõ từ khoá và thấy song, artist, album khớp, **để** tìm đúng thứ mình cần.

`M` · FR-DIS-01 · Rule 28 · S2-L-02 · Linh · `/search?q=`

- **US-11-AC1** Cho bài "Late Bus", khi tìm `late bus`, thì bài có trong nhóm `songs` (không phân biệt hoa thường); kết quả có 3 nhóm `songs`, `artists`, `albums`.
- **US-11-AC2** Cho `q` rỗng hoặc dài hơn 100 ký tự, khi tìm, thì nhận 400 `VALIDATION_FAILED`.
- **US-11-AC3** Cho không truyền `limit`, thì mỗi nhóm tối đa 10 kết quả; cho `limit = 50`, thì mỗi nhóm tối đa 50. *(Contract chưa nói `limit` > 50 bị chặn 400 hay tự giới hạn về 50 — Linh chốt trong `search.md` rồi bổ sung AC.)*
- **US-11-AC4** Cho item đã bị gỡ khớp từ khoá, khi tìm, thì item đó không xuất hiện (Rule 28).
- **US-11-AC5** Cho người dùng gõ trên ô tìm kiếm, thì request gửi sau 300 ms ngừng gõ, URL cập nhật `?q=`; không có kết quả thì hiện trạng thái rỗng.

---

## E4 Phát nhạc

### US-06 Phát nhạc và ghi lượt nghe

**Là** listener, **tôi muốn** phát, tạm dừng, chuyển bài, **và** hệ thống ghi đúng mỗi lần nghe, **để** chart và thống kê phản ánh đúng thực tế.

`M` · FR-PLY-01, 02, 03 · Rule 12, 13, 14, 27 · S1-TA-02, S1-TA-03 · Tuấn Anh · player bar

- **US-06-AC1** Cho đã đăng nhập, khi bấm một bài, thì bài phát và player bar hiện ảnh bìa, tên bài, artist, tiến độ.
- **US-06-AC2** Cho bài đang phát, khi pause rồi resume, thì vẫn chỉ là 1 play và thời gian pause không được cộng vào `secondListened` (Rule 12).
- **US-06-AC3** Cho bài phát đến hết, thì FE gửi đúng 1 `POST /api/plays` và tự phát bài kế trong queue.
- **US-06-AC4** Cho bài đang phát, khi bấm next hoặc chọn bài khác, thì bài trước được ghi đúng 1 play.
- **US-06-AC5** Cho bài đang phát, khi đóng tab, thì play được gửi bằng `fetch` với `keepalive: true` trong sự kiện `pagehide`.
- **US-06-AC6** Cho `secondListened = 15`, thì `isStream = true`; cho `secondListened = 14`, thì `isStream = false` nhưng play vẫn có trong lịch sử (Rule 13).
- **US-06-AC7** Cho `secondListened` âm hoặc lớn hơn thời lượng bài, hoặc `startedTime` ở tương lai hơn 1 phút, thì nhận 400 `INVALID_PLAY` và không có dòng `play` nào.
- **US-06-AC8** Cho một listener nghe một bài 3 lần, thì có 3 dòng `play` riêng (Rule 14).
- **US-06-AC9** Cho artist nghe bài của chính mình ≥ 15 giây, thì play đó là stream (Rule 27).
- **US-06-AC10** Cho chưa đăng nhập, khi bấm phát, thì bị chuyển `/login` và không có request `POST /api/plays`.
- **US-06-AC11** Cho bài đã bị gỡ, khi ghi play, thì nhận 404.

---

## E5 Thư viện cá nhân

### US-07 Playlist

**Là** listener, **tôi muốn** tạo playlist, thêm, xoá, sắp xếp bài và chọn public hay private, **để** gom nhạc theo ý mình và chia sẻ khi muốn.

`M` · FR-LIB-01, 02, 03 · Rule 15, 16 · S2-HA-01, S2-HA-02 · Hoàng Anh · `/library`, `/playlists/[id]`

- **US-07-AC1** Cho tên 1–100 ký tự, khi tạo playlist, thì nhận 201, chủ sở hữu là mình, mặc định private (Rule 15).
- **US-07-AC2** Cho playlist của mình, khi đổi tên hoặc chuyển public/private, thì thay đổi được lưu; người khác sửa hoặc xoá thì nhận 403.
- **US-07-AC3** Cho playlist private của người khác, khi mở, thì nhận 404; playlist public của người khác mở được nhưng không có nút sửa.
- **US-07-AC4** Cho bài chưa có trong playlist, khi thêm, thì bài nằm cuối danh sách; thêm lần nữa thì nhận 409 `SONG_ALREADY_IN_PLAYLIST` (Rule 16).
- **US-07-AC5** Cho playlist 5 bài, khi xoá bài ở vị trí 2, thì các vị trí còn lại là 1..4 liên tục.
- **US-07-AC6** Cho danh sách `songIds` đúng tập bài hiện có, khi đổi thứ tự, thì nhận 204 và thứ tự mới được lưu; sai tập (thiếu, thừa, trùng) thì nhận 400 `INVALID_PLAYLIST_ORDER` và thứ tự không đổi.
- **US-07-AC7** Cho bài trong playlist bị admin gỡ, khi mở playlist, thì bài đó không hiện (Rule 28).
- **US-07-AC8** Cho `GET /api/library/users/{userId}/playlists`, thì chỉ có playlist public của user đó.
- **US-07-AC9** Cho playlist của mình, khi xoá, thì nhận 204 và playlist không còn trong thư viện.

### US-08 Liked songs

**Là** listener, **tôi muốn** like một bài để lưu vào Liked Songs, **để** nghe lại nhanh mà không cần tạo playlist.

`M` · FR-LIB-04 · Rule 17 · S2-HA-01, S2-HA-02 · Hoàng Anh · `/library/liked`

- **US-08-AC1** Cho bài chưa like, khi like, thì nút đổi thành "Liked" và bài đứng đầu Liked Songs.
- **US-08-AC2** Cho bài đã like, khi like lần nữa, thì nhận 204 và vẫn chỉ có 1 bản ghi (idempotent).
- **US-08-AC3** Cho bài đã like, khi unlike, thì bài biến mất khỏi Liked Songs; unlike bài chưa like vẫn nhận 204.
- **US-08-AC4** Cho like hoặc unlike, thì không playlist nào thay đổi (Rule 17).
- **US-08-AC5** Cho `GET /api/library/liked/ids?songIds=1,2,3`, thì nhận đúng các id trong danh sách mà mình đã like.
- **US-08-AC6** Cho trang Liked Songs, khi bấm phát, thì toàn bộ danh sách thành queue.

### US-09 Follow artist

**Là** listener, **tôi muốn** follow artist mình thích, **để** theo dõi họ và thấy họ trong danh sách đang follow.

`M` · FR-LIB-05 · Rule 18 · S2-HA-01, S2-HA-02 · Hoàng Anh · `/library/following`, nút Follow ở trang artist

- **US-09-AC1** Cho artist chưa follow, khi follow, thì nhận `following = true` và `followerCount` tăng 1 ngay trên màn hình.
- **US-09-AC2** Cho artist đã follow, khi follow lần nữa, thì `followerCount` không đổi.
- **US-09-AC3** Cho artist đã follow, khi unfollow, thì bản ghi follow bị xoá và `followerCount` giảm 1 (Rule 18).
- **US-09-AC4** Cho khách chưa đăng nhập, khi gọi `GET /api/library/following/{artistId}`, thì nhận `following = false` kèm số follower.
- **US-09-AC5** Cho trang `/library/following`, thì thấy mọi artist mình đang follow kèm thời điểm follow.
- **US-09-AC6** Cho artist không tồn tại hoặc đã bị gỡ, khi follow, thì nhận 404.

---

## E6 Chart và thống kê

### US-14 Chart hằng ngày

**Là** người dùng, **tôi muốn** xem top 10 bài, artist, listener theo kỳ kèm xu hướng lên xuống, **để** biết cái gì đang được nghe nhiều.

`M` · FR-CHT-01..05, FR-DIS-06 · Rule 13, 21, 22, 23, 24, 27 · S2-TA-01, S2-TA-02 · Tuấn Anh · `/charts`

- **US-14-AC1** Cho 00:00 giờ Asia/Ho_Chi_Minh, thì hệ thống tạo 9 chart (3 loại × 3 kỳ) trong 1 transaction; backend khởi động mà hôm nay chưa có chart thì tạo ngay (Rule 21).
- **US-14-AC2** Cho không có endpoint nào cho admin tạo chart, thì chart chỉ đến từ scheduler (Rule 21).
- **US-14-AC3** Cho play < 15 giây hoặc play của bài đã gỡ, thì không được tính vào chart (Rule 13, 28).
- **US-14-AC4** Cho bài collab của A (main) và B (featured) có 10 stream, thì artist chart cộng 10 stream cho cả A và B (Rule 22).
- **US-14-AC5** Cho hai bài cùng số stream, thì bài có nhiều listener khác nhau hơn đứng trên; vẫn hoà thì bài đạt mốc sớm hơn (`reached_time`) đứng trên. Listener chart hoà stream thì ai đạt sớm hơn đứng trên (Rule 23).
- **US-14-AC6** Cho chart trước cùng loại và kỳ, thì mỗi dòng có `previousRank`; rank nhỏ hơn trước là `up`, lớn hơn là `down`, bằng là `same`, chưa có là `new` (Rule 24).
- **US-14-AC7** Cho mỗi chart, thì có tối đa 10 dòng.
- **US-14-AC8** Cho trang `/charts`, thì có 3 tab loại × 3 kỳ, mỗi dòng hiện rank, badge ▲/▼/–/NEW, số stream, dòng "Cập nhật lúc …"; bấm bài trên song chart thì phát; chưa có chart thì hiện trạng thái rỗng.

### US-15 Thống kê cá nhân

**Là** listener, **tôi muốn** xem lịch sử nghe, top bài/artist/genre và thời gian nghe, **để** hiểu thói quen nghe nhạc của mình.

`M` · FR-LST-01..04 · Rule 13, 26 · S2-TA-03 · Tuấn Anh · `/stats`

- **US-15-AC1** Cho lịch sử có play ≥ 15 s và < 15 s, khi xem, thì cả hai đều có, mới nhất trước, play < 15 s đánh dấu không phải stream; lọc `from`/`to` chỉ trả play trong khoảng đó (Rule 13).
- **US-15-AC2** Cho một kỳ, khi xem tóm tắt, thì top 5 bài, artist, genre chỉ tính stream.
- **US-15-AC3** Cho `granularity = day | week | month`, thì thời gian nghe được nhóm đúng theo ngày, tuần ISO, tháng.
- **US-15-AC4** Cho mình nằm trong listener chart cùng kỳ, thì thấy thứ hạng; không có thì `listenerChartRank = null`.
- **US-15-AC5** Cho mọi endpoint `/api/stats/me/**`, thì dữ liệu chỉ của user trong token; không có tham số nào xem được dữ liệu người khác (Rule 26).

### US-16 Artist analytics

**Là** artist, **tôi muốn** xem stream, monthly listeners, follower và giờ nghe nhiều, **để** biết nhạc của mình được đón nhận thế nào.

`M` · FR-ANL-01..07 · Rule 19, 22, 25, 26, 27 · S3-TA-01 · Tuấn Anh · `/studio/analytics`

- **US-16-AC1** Cho artist gọi `/api/stats/artist/**`, thì `artistId` lấy từ token, mọi tham số id khác bị bỏ qua; người không phải artist nhận 403 (Rule 19, 26).
- **US-16-AC2** Cho một kỳ, thì tổng stream gồm cả bài mình là featured và lượt mình tự nghe (Rule 22, 27).
- **US-16-AC3** Cho 3 listener khác nhau có stream trong 30 ngày qua và 1 listener chỉ nghe 31 ngày trước, thì `monthlyListeners = 3` (Rule 25).
- **US-16-AC4** Cho danh sách bài, thì mỗi bài có `streams`, `rank`, và `previousStreams`/`previousRank` của kỳ liền trước cùng độ dài.
- **US-16-AC5** Cho follower, thì thấy tổng số, số mới trong 7 và 30 ngày, và danh sách người follow có phân trang (Rule 19).
- **US-16-AC6** Cho stream theo giờ, thì luôn có đủ 24 phần tử giờ 0–23, giờ không có stream là 0.
- **US-16-AC7** Cho bài hoặc chính mình đang nằm trên chart, thì thấy loại chart, kỳ và thứ hạng hiện tại.

---

## E7 Quản trị

### US-12 Kiểm duyệt catalogue

**Là** admin, **tôi muốn** sửa, gỡ, khôi phục song/album/artist và quản lý genre, **để** catalogue luôn đúng và sạch.

`M` · FR-MOD-01..05 · Rule 5, 11, 28 · S2-L-04, S2-HA-03, S2-HA-04 · Hoàng Anh (API, UI), Linh (dữ liệu) · `/admin/catalog`, `/admin/genres`

- **US-12-AC1** Cho tài khoản không phải admin, khi gọi `/api/admin/**`, thì nhận 403; mở `/admin/*` thì bị chuyển `/`.
- **US-12-AC2** Cho từ khoá `q` và bộ lọc `removed`, khi xem danh sách song/album/artist, thì chỉ có item khớp; không truyền `removed` thì có cả hai loại.
- **US-12-AC3** Cho một bài, khi gỡ, thì `removed_by` là admin hiện tại, `removed_time` là lúc gỡ; bài biến mất khỏi newest, search, genre, playlist, trang artist; danh sách admin vẫn thấy kèm ai gỡ, lúc nào (Rule 28).
- **US-12-AC4** Cho bài đã gỡ, khi khôi phục, thì `removed_by` và `removed_time` về null và bài hiện lại với listener. *(S)*
- **US-12-AC5** Cho album hoặc artist bị gỡ, thì mọi bài của album đó, hoặc mọi bài có main artist đó, bị ẩn với listener mà không cần gỡ từng bài (Rule 28).
- **US-12-AC6** Cho sửa genre của bài thành danh sách rỗng, thì nhận 400 `GENRE_REQUIRED` (Rule 5).
- **US-12-AC7** Cho tên genre đã tồn tại, khi tạo hoặc đổi tên, thì nhận 409 `GENRE_NAME_TAKEN` (Rule 11).
- **US-12-AC8** Cho genre còn bài dùng, khi xoá, thì nhận 409 `GENRE_IN_USE` và genre còn nguyên; genre không còn bài thì xoá được (Rule 11).

### US-17 Dashboard nền tảng

**Là** admin, **tôi muốn** xem tổng quan nền tảng, stream theo ngày, chart và follower của mọi artist, **để** theo dõi sức khoẻ của nền tảng.

`M` · FR-ADM-01, 02, 03 · Rule 20, 26 · S3-TA-02 (API), S3-HA-02 (UI) · Tuấn Anh, Hoàng Anh · `/admin/dashboard`

- **US-17-AC1** Cho admin, khi mở dashboard, thì thấy tổng số bài, user, artist và stream hôm nay (Rule 26).
- **US-17-AC2** Cho khoảng `from`–`to`, thì stream theo ngày có đủ mọi ngày trong khoảng, ngày không có stream là 0.
- **US-17-AC3** Cho dashboard, thì hiện cả 3 chart (song, artist, listener).
- **US-17-AC4** Cho bảng follower, thì mỗi artist có tổng follower và số mới 7/30 ngày; bấm vào thì thấy danh sách follower có phân trang (Rule 20).
- **US-17-AC5** Cho tài khoản không phải admin, khi gọi `/api/admin/stats/**`, thì nhận 403.

---

## Truy vết

### Story → FR → task

| Story | FR | Task | Owner |
|---|---|---|---|
| US-01 | FR-ACC-01, 02, 03, 07 | S1-HA-03, S1-HA-04 | Hoàng Anh |
| US-02 | FR-ACC-06 | S1-HA-03, S2-HA-04 | Hoàng Anh |
| US-03 | FR-ACC-04, 05 | S1-L-04, S1-L-05 | Linh |
| US-04 | FR-STU-01 | S1-L-04, S1-L-05 | Linh |
| US-05 | FR-DIS-02, 03 | S1-L-02, S1-L-05 | Linh |
| US-06 | FR-PLY-01, 02, 03 | S1-TA-02, S1-TA-03 | Tuấn Anh |
| US-07 | FR-LIB-01, 02, 03 | S2-HA-01, S2-HA-02 | Hoàng Anh |
| US-08 | FR-LIB-04 | S2-HA-01, S2-HA-02 | Hoàng Anh |
| US-09 | FR-LIB-05 | S2-HA-01, S2-HA-02 | Hoàng Anh |
| US-10 | FR-DIS-03, 04, 05 | S2-L-01 | Linh |
| US-11 | FR-DIS-01 | S2-L-02 | Linh |
| US-12 | FR-MOD-01..05 | S2-L-04, S2-HA-03, S2-HA-04 | Hoàng Anh, Linh |
| US-13 | FR-STU-02..05 | S1-L-05, S2-L-03, S3-L-01 | Linh |
| US-14 | FR-CHT-01..05, FR-DIS-06 | S2-TA-01, S2-TA-02 | Tuấn Anh |
| US-15 | FR-LST-01..04 | S2-TA-03 | Tuấn Anh |
| US-16 | FR-ANL-01..07 | S3-TA-01 | Tuấn Anh |
| US-17 | FR-ADM-01..03 | S3-TA-02, S3-HA-02 | Tuấn Anh, Hoàng Anh |

Task không gắn story (nền tảng, dữ liệu, chất lượng): S1-HA-01, S1-HA-02, S1-HA-05, S1-L-01, S1-L-03, S1-TA-01, S3-HA-01, S3-L-02, S3-ALL.

### Rule → story

| Rule | Story | Rule | Story | Rule | Story | Rule | Story |
|---|---|---|---|---|---|---|---|
| 1 | US-03 | 8 | US-04 | 15 | US-01, US-07 | 22 | US-14, US-16 |
| 2 | US-01, US-02 | 9 | US-04, US-13 | 16 | US-07 | 23 | US-14 |
| 3 | US-01, US-02 | 10 | US-04, US-05 | 17 | US-08 | 24 | US-14 |
| 4 | US-03 | 11 | US-12 | 18 | US-09 | 25 | US-16 |
| 5 | US-04, US-12, US-13 | 12 | US-06 | 19 | US-16 | 26 | US-15, US-16, US-17 |
| 6 | US-04, US-13 | 13 | US-06, US-13, US-14, US-15 | 20 | US-17 | 27 | US-06, US-14, US-16 |
| 7 | US-04, US-13 | 14 | US-06 | 21 | US-14 | 28 | US-05, US-07, US-10, US-11, US-12, US-14 |
