# Business rules (bản text của Proposal §3 — để agent đọc nhanh)

> Nguồn gốc: `docs/Project Proposal - Group 5.pdf` §3, §6.3. **[SHARED]** — không tự ý đổi nội dung rule.
> Cột "Kiểm tra ở đâu": DB = constraint/trigger trong `database/init.sql` (đã có); còn lại module phải tự validate và viết test.

| # | Rule | Kiểm tra ở đâu | Owner |
|---|---|---|---|
| 1 | Artist cũng là listener, nhưng không thể là admin | DB trigger + `POST /api/studio/profile` (403) | Linh |
| 2 | Username và email là duy nhất trên mọi tài khoản | DB unique + auth/user trả 409 | Hoàng Anh |
| 3 | Mật khẩu không lưu plain text, chỉ hash | BCrypt trong auth | Hoàng Anh |
| 4 | Mỗi tài khoản artist có đúng 1 artist profile và ngược lại | DB PK=FK (`artist.artist_id`) + 409 `ALREADY_ARTIST` | Linh |
| 5 | Mỗi bài hát thuộc ít nhất 1 genre, có thể nhiều | DB deferred trigger + validate upload/sửa | Linh |
| 6 | Bài hát thuộc tối đa 1 album; không album = single | DB (`song.album_id` nullable) | Linh |
| 7 | Album thuộc đúng 1 artist (người tạo) | DB + studio chỉ cho gắn album của mình | Linh |
| 8 | Mỗi bài được credit cho ít nhất 1 artist | DB deferred trigger | Linh |
| 9 | Mỗi bài có đúng 1 main artist, còn lại là featured | DB unique partial index + trigger; người upload = main | Linh |
| 10 | Ghi lại thời điểm phát hành (`uploaded_time`) | DB default now(); "Newest releases" sắp theo cột này | Linh |
| 11 | Không xoá được genre còn bài dùng; tên genre duy nhất | DB `ON DELETE RESTRICT` + unique → 409 | Linh (impl) / Hoàng Anh (API) |
| 12 | Mỗi lần dừng phát (hết bài / chọn bài khác / skip / đóng app) tạo 1 play; pause không phải dừng | Player FE + `POST /api/plays` | Tuấn Anh |
| 13 | Play là stream chỉ khi nghe >= 15 giây; play ngắn hơn vẫn nằm trong lịch sử | Query stats/chart lọc `second_listened >= 15` | Tuấn Anh |
| 14 | Nghe 1 bài bao nhiêu lần cũng được, mỗi lần 1 record | PK `play (user_id, song_id, started_time)`: mỗi lần nghe khác `started_time`; gửi lại đúng play đó thì bỏ qua (`ON CONFLICT DO NOTHING`) | Tuấn Anh |
| 15 | Playlist do đúng 1 user tạo, public hoặc private | DB + library kiểm quyền | Hoàng Anh |
| 16 | 1 bài xuất hiện tối đa 1 lần trong 1 playlist | DB PK + 409 | Hoàng Anh |
| 17 | Like để thêm vào Liked Songs, tách biệt với playlist | library | Hoàng Anh |
| 18 | Follow / unfollow artist; unfollow xoá follow | library | Hoàng Anh |
| 19 | Artist chỉ xem follower list và phân tích follower của chính mình | stats `/api/stats/artist/**` lấy artistId từ token | Tuấn Anh |
| 20 | Admin xem follower list và thống kê follower của mọi artist | stats `/api/admin/stats/**` | Tuấn Anh |
| 21 | Chart do hệ thống tạo mỗi ngày lúc 00:00, không do admin | ChartScheduler (cron) | Tuấn Anh |
| 22 | Stream của bài collab tính cho mọi artist được credit | chart/stats join `song_artist` | Tuấn Anh |
| 23 | Tie-breaker top 10: song/artist: nhiều distinct listener hơn, rồi reached time sớm hơn; listener: reached time sớm hơn | ChartScheduler | Tuấn Anh |
| 24 | Mỗi vị trí trên chart có trạng thái up / down / unchanged / new entry | `previous_rank` → `movement` | Tuấn Anh |
| 25 | Monthly listeners = số listener khác nhau có >= 1 stream bài của artist trong 30 ngày gần nhất | stats | Tuấn Anh |
| 26 | Listener và artist chỉ xem thống kê của mình; admin xem số liệu toàn nền tảng | stats | Tuấn Anh |
| 27 | Artist nghe bài của chính mình vẫn tính stream | Không lọc theo user khi tính | Tuấn Anh |
| 28 | Admin gỡ song/album/artist thì ghi admin nào gỡ; item bị gỡ ẩn với listener | DB trigger (removed_by là admin) + catalog lọc `removed_by IS NULL` | Linh (impl) / Hoàng Anh (API) |

Ràng buộc bổ sung (§6.3): `play.second_listened <= song.duration` (DB trigger); chart entry chỉ tham chiếu chart đúng type (DB trigger).
