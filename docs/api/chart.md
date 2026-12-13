# API — chart

Owner: **[Tuấn Anh]** · package `com.musicplatform.chart` · Spec 2.7, 4.6 · Rules 21, 22, 23, 24, 27

```ts
type ChartType = "song" | "artist" | "listener";
type ChartPeriod = "last_7_days" | "current_month" | "all_time";
type Movement = "up" | "down" | "same" | "new";
interface ChartEntry {
  rank: number; previousRank: number | null; movement: Movement;   // movement suy ra từ previousRank (Rule 24)
  totalStream: number; distinctListener: number | null;            // null với listener chart
  totalListeningTime: number; reachedTime: string;
  song?: SongSummary; artist?: ArtistSummary; user?: UserSummary;  // đúng 1 field theo type
}
interface ChartResponse { chartId: number; type: ChartType; period: ChartPeriod; generatedTime: string; entries: ChartEntry[] }
```

| Method | Path | Quyền | Response | Lỗi |
|---|---|---|---|---|
| GET | `/api/charts/{type}?period=last_7_days` | public | `ChartResponse` mới nhất của type+period (tối đa 10 entry) | 404 nếu chưa có chart |
| GET | `/api/charts/latest` | public | `{ generatedTime: string \| null }` | |

### Thuật toán (ChartScheduler) — chạy 00:00 Asia/Ho_Chi_Minh (Rule 21) và lúc khởi động nếu hôm nay chưa có chart

- Stream = play có `second_listened >= 15` trong kỳ: `last_7_days` = [now−7d, now), `current_month` = [đầu tháng, now), `all_time`.
- Song chart: group theo song (bỏ song đã gỡ). Artist chart: mỗi stream cộng cho **mọi** artist được credit (`song_artist`, Rule 22).
- Listener chart: group theo `play.user_id`, `total_listening_time` = tổng `second_listened` của stream.
- Xếp hạng: `total_stream` DESC → song/artist: `distinct_listener` DESC → `reached_time` ASC; listener: `reached_time` ASC (Rule 23).
- `reached_time` = `started_time` của stream cuối cùng (stream thứ N) trong kỳ của item đó.
- `previous_rank` = rank của item trong chart gần nhất trước đó cùng type+period, null nếu không có (Rule 24).
- Mỗi lần chạy: 9 chart (3 type × 3 period), 1 transaction.
