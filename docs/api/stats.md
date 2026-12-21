# API — stats (listener stats, artist analytics, admin dashboard)

Owner: **[Tuấn Anh]** · package `com.musicplatform.stats` · Spec 2.8, 4.7, 4.8, 4.9 · Rules 13, 19, 20, 22, 25, 26, 27
Đọc dữ liệu bằng native SQL (ngoại lệ đã thống nhất ở AGENTS.md §4), không ghi bảng của module khác.

## Types

```ts
type StatsPeriod = "last_7_days" | "last_30_days" | "current_month" | "all_time";
interface PlayHistoryItem { playId: number; startedTime: string; secondListened: number; isStream: boolean; song: SongSummary }
interface RankedSong   { song: SongSummary; streams: number }
interface RankedArtist { artist: ArtistSummary; streams: number }
interface RankedGenre  { genre: GenreDto; streams: number }
interface ListenerSummary { period: StatsPeriod; totalStreams: number; totalListeningSec: number;
  topSongs: RankedSong[]; topArtists: RankedArtist[]; topGenres: RankedGenre[];   // top 5 mỗi loại
  listenerChartRank: number | null }                                              // rank trên listener chart cùng kỳ (nếu có)
interface TimeBucket { bucket: string; seconds: number }                         // bucket: "2026-12-14" | "2026-W51" | "2026-12"
interface ArtistOverview { period: StatsPeriod; totalStreams: number; monthlyListeners: number;  // Rule 25: distinct listener 30 ngày
  followerCount: number; newFollowers7d: number; newFollowers30d: number;
  chartPositions: { type: "song" | "artist"; period: string; rank: number; song?: SongSummary }[] }
interface ArtistSongStat { song: SongSummary; streams: number; previousStreams: number; rank: number; previousRank: number | null } // kỳ trước = kỳ liền trước cùng độ dài
interface HourBucket { hour: number; streams: number }                           // 0..23
interface FollowerItem { user: UserSummary; followedTime: string }
interface AdminOverview { totalSongs: number; totalUsers: number; totalArtists: number; streamsToday: number }
interface DayBucket { date: string; streams: number }
interface ArtistFollowerStat { artist: ArtistSummary; followerCount: number; newFollowers7d: number; newFollowers30d: number }
```

| Method | Path | Quyền | Response | Rule |
|---|---|---|---|---|
| GET | `/api/stats/me/history?from&to&page&size` | đăng nhập | `PageResponse<PlayHistoryItem>` mới nhất trước, gồm cả play < 15s | 13 |
| GET | `/api/stats/me/summary?period` | đăng nhập | `ListenerSummary` | 26 |
| GET | `/api/stats/me/listening-time?granularity=day\|week\|month&from&to` | đăng nhập | `TimeBucket[]` | 26 |
| GET | `/api/stats/artist/overview?period` | artist | `ArtistOverview` (chỉ của mình) | 19, 22, 25, 27 |
| GET | `/api/stats/artist/songs?period` | artist | `ArtistSongStat[]` | 22 |
| GET | `/api/stats/artist/streams-by-hour?period` | artist | `HourBucket[]` (24 phần tử) | |
| GET | `/api/stats/artist/followers?page&size` | artist | `PageResponse<FollowerItem>` | 19 |
| GET | `/api/admin/stats/overview` | admin | `AdminOverview` | 26 |
| GET | `/api/admin/stats/streams-per-day?from&to` | admin | `DayBucket[]` (đủ mọi ngày, 0 nếu không có) | 26 |
| GET | `/api/admin/stats/artists/followers?page&size` | admin | `PageResponse<ArtistFollowerStat>` | 20 |
| GET | `/api/admin/stats/artists/{artistId}/followers?page&size` | admin | `PageResponse<FollowerItem>` | 20 |
