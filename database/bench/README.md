# Index benchmark — bảng `play`

Chứng minh các index trên bảng `play` (xem `database/init.sql`) có tác dụng thật, bằng số đo trên dữ liệu lớn.
DB demo chỉ có khoảng 20.000 lượt nghe; ở cỡ đó PostgreSQL quét cả bảng còn nhanh hơn dùng index, nên không thấy khác biệt.
Bộ này dựng một **DB thử nghiệm riêng** có khoảng 3 triệu lượt nghe, rồi đo đúng các câu SQL trong code khi có và khi không có index.

## Chạy

Cần `docker compose up -d` và DB demo `music_platform` đã seed. Chạy từ thư mục gốc repo, bằng Git Bash trên Windows:

```bash
database/bench/run.sh            # dựng DB thử nghiệm (vài phút) rồi đo, in bảng kết quả
database/bench/run.sh measure    # chỉ đo lại (DB thử nghiệm đã có)
```

- DB thử nghiệm tên `music_platform_idx`, là bản sao của `music_platform` cộng thêm dữ liệu từ [`01_setup.sql`](01_setup.sql). DB demo không bị sửa.
- Dữ liệu thêm vào: 20.000 listener `bench_*` và 3 triệu lượt nghe rải đều 365 ngày, **ghi theo thứ tự thời gian** như dữ liệu thật. Nếu ghi lộn xộn, các dòng của một ngày nằm rải khắp bảng, index phải đọc gần như mọi trang và không nhanh hơn quét toàn bảng.
- Mỗi kịch bản "bỏ index" chạy `DROP INDEX` trong một transaction rồi `ROLLBACK`, nên index luôn còn nguyên. Mỗi query chạy 2 lần, lấy lần thứ hai (cache đã ấm).
- Xoá DB thử nghiệm khi xong: `docker exec mp-postgres psql -U music -d postgres -c "DROP DATABASE music_platform_idx"`.

## Trình bày trực tiếp (pgAdmin hoặc psql)

[`02_demo.sql`](02_demo.sql) có từng cặp `EXPLAIN ANALYZE` có index / bỏ index để chạy tay trên `music_platform_idx`.
Nhìn dòng `Index Scan using idx_play_started` so với `Seq Scan on play`, và `Execution Time` ở cuối mỗi plan.

## Kết quả

Đo ngày 27/12/2026 trên laptop dev (PostgreSQL 17 trong Docker): 3.020.004 lượt nghe, trong đó 1.563.858 stream; 20.077 user; 177 bài.
Bảng `play` nặng 170 MB, 4 index của nó nặng tổng 400 MB. `started_time` có hệ số tương quan 0,967 với thứ tự trên đĩa.

| # | Câu query (trong code) | Có index | Bỏ index | Index được dùng |
|---|---|---:|---:|---|
| Q1 | Admin: stream theo ngày, 7 ngày (`AdminStatsRepository.getStreamsPerDay`) | **34 ms** | 108 ms (quét toàn bảng) | `idx_play_started` |
| Q2 | Chart bài hát, 1 ngày (`ChartQueryRepository.querySongChartData`) | **6 ms** | 9 ms nếu còn `idx_play_song` · 130 ms nếu bỏ cả hai | `idx_play_started` |
| Q2m | Cùng query, 30 ngày | 195 ms | 213 ms | `idx_play_started` (lợi ít) |
| Q3 | Lịch sử nghe 1 user (`ListenerStatsRepository.findHistory`) | 0,09 ms | 0,16 ms nếu còn PK · 69 ms nếu bỏ cả PK | `idx_play_user`, PK dùng thay được |
| Q4 | Artist 1 bài, tổng stream 30 ngày (`ArtistStatsRepository.countTotalStreams`) | **2 ms** | 28 ms | `idx_play_song` |
| Q4 | Artist 1 bài, 365 ngày | **19 ms** | 217 ms | `idx_play_song` |
| Q4 | Artist nhiều bài nhất (22 bài), 365 ngày | 549 ms | **248 ms** (quét toàn bảng) | `idx_play_song` làm **chậm hơn** |

Chi phí: chèn 200.000 lượt nghe mất 12,7 giây khi có 3 index phụ, so với 11,5 giây khi không có (chậm hơn khoảng 10%).
Dung lượng: `play_pkey` 137 MB, `idx_play_song` 97 MB, `idx_play_user` 97 MB, `idx_play_started` 69 MB.

Bảng đầy đủ (có cột buffers) là output của `run.sh`. Máy khác cho số tuyệt đối khác, nhưng tỉ lệ giữa các kịch bản tương tự.

## Kết luận

- **`idx_play_started (started_time)` cần giữ.** Dashboard admin và chart theo ngày/tuần chỉ đọc một khoảng thời gian ngắn; không có index thì phải quét cả bảng (nhanh hơn 3 đến 20 lần khi có index).
- **`idx_play_song (song_id, started_time)` cần giữ.** Trang phân tích của artist lọc theo vài bài hát; với một artist bình thường (1 bài) index nhanh hơn 11 đến 14 lần. Nó cũng là đường dự phòng cho chart khi thiếu `idx_play_started`.
- **`idx_play_user (user_id, started_time)` gần như thừa.** Khoá chính `(user_id, song_id, started_time)` đã bắt đầu bằng `user_id`, nên bỏ index này thì lịch sử nghe chỉ chậm từ 0,09 lên 0,16 ms, vẫn tức thì. Đổi lại nó tốn 97 MB và làm chậm mọi lần ghi. Có thể bỏ khỏi `init.sql` (PR `shared:` riêng nếu nhóm đồng ý).
- **Index không phải lúc nào cũng thắng.** Khi query lọc ra một phần lớn bảng (chart cả tháng, hay artist 22 bài trong cả năm), đọc tuần tự cả bảng rẻ hơn nhảy theo index; trường hợp artist 22 bài, planner còn chọn index và chậm gấp đôi.
- **Ít dữ liệu thì không chứng minh được.** Index trên các bảng nhỏ (`album`, `genre`, `follow`, `playlist`…) phục vụ join và xoá theo khoá ngoại khi dữ liệu lớn lên; với vài trăm dòng PostgreSQL quét thẳng cả bảng.
- Tìm kiếm `ILIKE '%từ%'` không dùng được index B-tree; muốn nhanh cần index GIN với extension `pg_trgm`, chưa làm trong bộ này.
