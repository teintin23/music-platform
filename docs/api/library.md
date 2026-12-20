# API — library

Owner: **[Hoàng Anh]** · package `com.musicplatform.library` · Spec 2.5, 2.6, 4.5 · Rules 15, 16, 17, 18

```ts
interface PlaylistSummary { id: number; name: string; isPublic: boolean; songCount: number; coverUrl: string | null; createdTime: string; owner: UserSummary }
interface PlaylistSongItem { position: number; addedTime: string; song: SongSummary }
interface PlaylistDetail extends PlaylistSummary { songs: PlaylistSongItem[] }          // sắp theo position
interface CreatePlaylistRequest { name: string; isPublic?: boolean }                     // name 1-100, mặc định private
interface UpdatePlaylistRequest { name?: string; isPublic?: boolean }
interface AddSongRequest        { songId: number }
interface ReorderRequest        { songIds: number[] }                                     // đúng tập song hiện có, thứ tự mới
interface LikedSongItem   { likedTime: string; song: SongSummary }
interface FollowedArtist  { artist: ArtistSummary; followedTime: string }
interface FollowState     { following: boolean; followerCount: number }
```

| Method | Path | Quyền | Request | Response | Lỗi | Rule |
|---|---|---|---|---|---|---|
| GET | `/api/library/playlists` | đăng nhập | — | `PlaylistSummary[]` của mình | | 15 |
| POST | `/api/library/playlists` | đăng nhập | `CreatePlaylistRequest` | 201 `PlaylistSummary` | 400 | 15 |
| GET | `/api/library/playlists/{id}` | public nếu `isPublic`, ngược lại chỉ owner | — | `PlaylistDetail` (bỏ song đã gỡ) | 404 (private của người khác cũng 404) | 15 |
| PATCH | `/api/library/playlists/{id}` | owner | `UpdatePlaylistRequest` | `PlaylistSummary` | 403, 404 | |
| DELETE | `/api/library/playlists/{id}` | owner | — | 204 | 403, 404 | |
| POST | `/api/library/playlists/{id}/songs` | owner | `AddSongRequest` | 201 `PlaylistSongItem` (thêm cuối) | 404 song, 409 `SONG_ALREADY_IN_PLAYLIST` | 16 |
| DELETE | `/api/library/playlists/{id}/songs/{songId}` | owner | — | 204 (dồn lại position 1..n) | 404 | |
| PUT | `/api/library/playlists/{id}/order` | owner | `ReorderRequest` | 204 (1 transaction, constraint deferred) | 400 `INVALID_PLAYLIST_ORDER` | |
| GET | `/api/library/users/{userId}/playlists` | public | — | `PlaylistSummary[]` public của user đó | | 4.5 |
| GET | `/api/library/liked?page&size` | đăng nhập | — | `PageResponse<LikedSongItem>` mới nhất trước | | 17 |
| GET | `/api/library/liked/ids?songIds=1,2,3` | đăng nhập | — | `number[]` (các id trong list mà mình đã like) | | 17 |
| PUT | `/api/library/liked/{songId}` | đăng nhập | — | 204 (idempotent) | 404 | 17 |
| DELETE | `/api/library/liked/{songId}` | đăng nhập | — | 204 (idempotent) | | 17 |
| GET | `/api/library/following` | đăng nhập | — | `FollowedArtist[]` | | 18 |
| GET | `/api/library/following/{artistId}` | public (following=false nếu chưa login) | — | `FollowState` | 404 | 18 |
| PUT | `/api/library/following/{artistId}` | đăng nhập | — | `FollowState` (count đã +1) | 404 | 18 |
| DELETE | `/api/library/following/{artistId}` | đăng nhập | — | `FollowState` | | 18 |

`coverUrl` của playlist = cover của bài đầu tiên đang hiện (hoặc null).

Bài bị admin gỡ (Rule 28) vẫn giữ dòng `playlist_song` / `liked_song` nhưng không được trả về:
- `songCount`, `coverUrl`, `songs` và `position` trả về chỉ tính bài đang hiện (đánh số lại 1..k).
- `PUT order`: `songIds` là đúng tập bài **đang hiện**; bài bị gỡ được xếp xuống cuối, giữ thứ tự cũ. Gỡ xong khôi phục thì bài hiện lại ở cuối.
- `GET liked`: lọc bài bị gỡ trước khi phân trang, `totalItems` chỉ đếm bài đang hiện.
- Like / follow / thêm vào playlist một bài hoặc artist đã gỡ → 404.
Java: `library.api.FollowQueryApi` — xem README §3.
