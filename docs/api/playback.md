# API — playback

Owner: **[Tuấn Anh]** · package `com.musicplatform.playback` · Spec 2.4, 4.4 · Rules 12, 13, 14, 27

```ts
interface RecordPlayRequest  { songId: number; startedTime: string; secondListened: number } // 0..min(30, duration)
interface RecordPlayResponse { isStream: boolean }                                          // isStream = secondListened >= 15
```

| Method | Path | Quyền | Request | Response | Lỗi | Rule |
|---|---|---|---|---|---|---|
| POST | `/api/plays` | đăng nhập | `RecordPlayRequest` | 201 `RecordPlayResponse` | 400 `INVALID_PLAY` (vượt duration, startedTime ở tương lai > 1 phút), 404 song | 12, 13, 14 |

Một lượt nghe được định danh bởi (user, `songId`, `startedTime`) — khoá của bảng `play` (ADR 0006). Gửi lại đúng lượt nghe đó vẫn trả 201 nhưng không ghi thêm dòng.

Khi nào FE gọi (Rule 12) — mỗi lần **dừng phát** tạo đúng 1 play: bài kết thúc · bấm next/chọn bài khác · đóng tab (`pagehide`, dùng `fetch(..., { keepalive: true })`). **Pause không phải dừng**: tạm dừng rồi phát tiếp vẫn là 1 play; `secondListened` = tổng giây thực nghe (không tính thời gian pause, tua không cộng dồn quá duration).
Chưa đăng nhập: không phát được (player yêu cầu login).
Play của artist nghe bài của chính mình vẫn tính (Rule 27).

Java: `playback.api.PlaybackQueryApi` — xem README §3.
