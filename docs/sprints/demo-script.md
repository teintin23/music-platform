# Kịch bản demo Muzique (S3)

Owner: **[Hoàng Anh]** · dùng cho buổi tập 20:00 và buổi demo chính thức · 15 phút + hỏi đáp.
Mỗi phần ghi **ai trình bày**, **làm gì** và **màn hình phải thấy gì**. Thấy khác điều cần thấy thì ghi lại để mở issue sau, đừng sửa giữa buổi demo.

## 0. Chuẩn bị (xong trước giờ demo 30 phút)

Chạy trên máy sạch, theo đúng README:

```bash
git clone https://github.com/teintin23/music-platform.git && cd music-platform
docker compose up -d                                   # DB tự nạp schema + seed
# chép 177 file mp3 (Drive nhóm) vào ./uploads/songs/
docker compose --profile seed run --rm seed-media      # in: "Da dong bo 177 file len s3://music/songs"
cd backend && ./mvnw spring-boot:run                   # Windows: mvnw.cmd spring-boot:run
cd frontend && npm install && npm run dev              # http://localhost:3000
```

- [ ] `http://localhost:3000` có mục **Mới phát hành**, bấm một bài là phát được.
- [ ] Để sẵn 2 file trên desktop: `demo-20s.mp3` (15–30 giây) và `demo-40s.mp3` (dài hơn 30 giây). Không commit hai file này.
- [ ] Mở sẵn 2 cửa sổ trình duyệt: cửa sổ thường cho listener/artist, cửa sổ ẩn danh cho admin.
- [ ] Phóng to trình duyệt 125% để người xem đọc được.

Tài khoản (mật khẩu đều là `password123`):

| Tài khoản | Vai trò | Dùng ở phần |
|---|---|---|
| `minh` | listener, có sẵn 3 playlist, 29 bài đã thích, theo dõi 9 nghệ sĩ | 2 |
| tài khoản mới đăng ký lúc demo, ví dụ `demo` + giờ phút (`demo2010`) | listener → artist | 3 |
| `admin` | admin | 5 |

## 1. Mở đầu — Hoàng Anh (1 phút)

- Muzique là web nghe nhạc có 3 vai trò: **listener** nghe nhạc và quản lý thư viện, **artist** đăng bài 15–30 giây và xem analytics, **admin** kiểm duyệt catalogue và xem dashboard.
- Dữ liệu demo gồm 177 bài preview Deezer, 75 nghệ sĩ, 54 album, 23 genre, sinh bằng `tools/seed`.
- Nhóm chia việc theo lát dọc: mỗi người làm trọn một nhóm tính năng, từ database đến giao diện.

## 2. Listener: tìm, nghe, thư viện — Hoàng Anh (3 phút)

| Bước | Làm | Phải thấy |
|---|---|---|
| 2.1 | Chưa đăng nhập, vào `/library` | Bị chuyển sang `/login` |
| 2.2 | Đăng nhập `minh` | Về trang chủ; sidebar có Playlist, Bài đã thích, Đang theo dõi |
| 2.3 | Tìm `love` | Ra các bài khớp từ khoá, ví dụ *Love Again*; bấm một bài là phát |
| 2.4 | Mở **Playlist** → *Chill cuối tuần* | Ảnh bìa là bài đầu, 12 bài, có nút ↑/↓ và nút gỡ |
| 2.5 | Bấm ↓ ở bài 1, rồi tải lại trang | Thứ tự mới vẫn còn sau khi tải lại (Rule 16) |
| 2.6 | Bấm **Công khai/Chuyển riêng tư** | Nhãn đổi giữa "Playlist công khai" và "Playlist riêng tư" (Rule 15) |
| 2.7 | Ở một bài trong danh sách, bấm ♥, rồi mở **Bài đã thích** | Bài vừa thích nằm đầu danh sách; **Phát tất cả** phát cả danh sách (Rule 17) |
| 2.8 | **Thêm vào playlist** một bài đã có trong playlist | Báo "Bài này đã có trong playlist" (Rule 16) |
| 2.9 | Mở trang nghệ sĩ *Mai*, bấm **Theo dõi** | Số người theo dõi tăng 1 ngay; mục **Đang theo dõi** có Mai kèm ngày theo dõi (Rule 18) |

> Bước 2.9 cần Linh gắn `FollowButton` vào trang nghệ sĩ. Nếu nút chưa có thì bỏ bước này, chỉ cho xem trang **Đang theo dõi**.

## 3. Artist: trở thành artist, đăng bài — Linh (3 phút)

| Bước | Làm | Phải thấy |
|---|---|---|
| 3.1 | Đăng ký tài khoản mới, vào **Tài khoản** → **Trở thành artist**, nhập nghệ danh | Thẻ đổi thành **Mở Studio**, không cần đăng nhập lại (Rules 1, 4) |
| 3.2 | Studio → **Đăng bài hát mới** với `demo-40s.mp3` | Bị chặn ngay khi chọn file: bài phải dài 15–30 giây (FR-STU-01) |
| 3.3 | Đăng lại với `demo-20s.mp3` nhưng không chọn genre | Bị từ chối: cần ít nhất một genre (Rule 5) |
| 3.4 | Chọn genre, đăng | Bài có trong **Bài hát của tôi**; trang chủ **Mới phát hành** có bài ở đầu (Rule 10) |
| 3.5 | Tạo album, sửa tên bài | Lưu được; listener thấy tên mới |

## 4. Phát nhạc, charts, thống kê — Tuấn Anh (3 phút)

| Bước | Làm | Phải thấy |
|---|---|---|
| 4.1 | Phát một bài, pause, resume, next; để một bài phát hết | Player bar chạy đúng, hết bài tự chuyển bài sau |
| 4.2 | Giải thích lượt nghe | Mỗi lần dừng ghi đúng một dòng `play`; nghe ≥ 15 giây mới tính stream (Rules 12–14) |
| 4.3 | Mở **Bảng xếp hạng**, đổi Bài hát / Nghệ sĩ / Listener × 7 ngày / Tháng này / Tất cả | Có badge lên / xuống / mới và thời gian cập nhật (Rules 21–24) |
| 4.4 | Mở **Thống kê** của listener | Top bài, nghệ sĩ, genre và thời gian nghe |
| 4.5 | Với tài khoản artist, mở **Studio → Analytics** | Chỉ thấy số liệu của chính mình (Rules 19, 25) |

## 5. Admin: kiểm duyệt và dashboard — Hoàng Anh (3 phút)

Dùng cửa sổ ẩn danh, đăng nhập `admin`.

| Bước | Làm | Phải thấy |
|---|---|---|
| 5.1 | Mở **Quản trị → Kiểm duyệt**, tìm một bài có trong *Chill cuối tuần* | Bảng có trạng thái và genre của bài |
| 5.2 | **Gỡ** bài đó | Bảng ghi người gỡ và thời gian gỡ. Ở cửa sổ của `minh`, tải lại: bài biến mất khỏi trang chủ, tìm kiếm và playlist (Rule 28) |
| 5.3 | **Khôi phục** | Bài hiện lại ở cả ba nơi |
| 5.4 | **Genre** → xoá *Pop* | Bị chặn vì genre còn bài dùng (Rule 11) |
| 5.5 | **Bảng điều khiển** | Tổng bài / user / nghệ sĩ / stream hôm nay, stream theo ngày, 3 chart, follower theo nghệ sĩ; bấm một nghệ sĩ ra danh sách follower (Rules 20, 26) |
| 5.6 | Ở cửa sổ `minh`, gõ `/admin` | Bị chuyển về trang chủ |

> Bước 5.5 cần #14 (charts, stats) và API admin stats (S3-TA-02) đã merge. Chưa có thì bỏ bước này.

## 6. Kết — Hoàng Anh (1 phút)

- Quy trình: SRS → user story có tiêu chí chấp nhận → contract API → mỗi task một nhánh và một PR → CI chạy `./mvnw test` và `npm run lint && npm run build` → review rồi merge.
- Mời hỏi đáp.

## Khi có sự cố

| Sự cố | Cách xử lý nhanh |
|---|---|
| Trang chủ trống, không có bài | Backend chưa chạy hoặc DB chưa seed: kiểm `docker compose ps`, xem log backend |
| Bấm bài không phát | Chưa chạy `seed-media`: chạy lại lệnh ở mục 0 |
| Đăng nhập báo sai mật khẩu với tài khoản seed | DB cũ: `docker compose down -v && docker compose up -d`, rồi chạy lại `seed-media` |
| Một bước hỏng giữa demo | Nói "phần này đang được sửa", chuyển sang bước tiếp theo; ghi lại để mở issue cho owner |
