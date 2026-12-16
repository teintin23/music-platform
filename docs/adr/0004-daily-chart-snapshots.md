# ADR 0004 — Chart tính sẵn mỗi ngày vào bảng snapshot

- **Trạng thái:** Accepted (Sprint 0, 13/12/2026; ghi thành văn bản 16/12/2026)
- **Liên quan:** FR-CHT-01..05 · NFR-PER-02 · Rule 13, 21, 22, 23, 24 · task S2-TA-01, S2-TA-02 · `docs/api/chart.md`

## Bối cảnh

Rule 21 yêu cầu chart do hệ thống tạo mỗi ngày lúc 00:00; Rule 24 yêu cầu mỗi vị trí so với chart trước (up/down/unchanged/new). Bảng `play` lớn dần mỗi ngày (seed ≈ 20.000 dòng), nên tính top 10 trực tiếp mỗi lần mở trang vừa chậm vừa không có "chart trước" ổn định để so sánh.

## Các phương án đã cân nhắc

| Phương án | Ưu | Nhược |
|---|---|---|
| Tính khi có request | Luôn mới nhất | Chậm khi `play` lớn; không có snapshot để so `previous_rank`; trái Rule 21 |
| Materialized view refresh theo lịch | Ít code Java | Khó lưu lịch sử nhiều ngày để so sánh; logic tie-breaker phức tạp trong một view |
| **Scheduler ghi snapshot vào `chart`, `chart_song`, `chart_artist`, `chart_listener`** | Đúng mô hình EERD (Ranks*); đọc nhanh; có lịch sử cho Rule 24 | Dữ liệu trễ tối đa 1 ngày |

## Quyết định

- `ChartScheduler` chạy theo `app.chart.cron` (`0 0 0 * * *`) múi giờ `app.chart.zone` (`Asia/Ho_Chi_Minh`), và chạy khi khởi động nếu hôm nay chưa có chart (để máy dev/demo luôn có dữ liệu).
- Mỗi lần chạy tạo 9 chart (3 type × 3 period) trong **1 transaction**; lỗi thì rollback, chart cũ vẫn hiển thị.
- Chỉ tính stream (`second_listened >= 15`, Rule 13), bỏ bài đã gỡ; artist chart cộng stream cho mọi artist được credit (Rule 22); tie-breaker theo Rule 23; `previous_rank` lấy từ chart gần nhất cùng type + period, `NULL` = new entry (Rule 24).
- Không có endpoint cho admin tạo chart. API chart và dashboard chỉ đọc snapshot.
- Ngoại lệ ranh giới module (AGENTS.md §4): `chart` được đọc mọi bảng bằng native SQL, không ghi bảng của module khác.

## Hệ quả

- Tốt: trang chart đọc tối đa 10 dòng/chart; lịch sử chart giữ lại để so sánh và kiểm tra.
- Phải chấp nhận: play hôm nay chỉ vào chart sau 00:00 hôm sau (hoặc sau khi restart backend lần đầu trong ngày). Demo phải nói rõ điều này.
- Việc phát sinh: test chart dùng dữ liệu tự tạo trong test (`@SpringBootTest` + `@Transactional`), không phụ thuộc seed.
