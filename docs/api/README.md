# API Contracts — quy ước chung

> **[SHARED]** Đây là "hợp đồng" giữa 3 agent. Code phải khớp 100% với file này và các file `docs/api/<domain>.md`.
> Muốn đổi contract: PR `shared:` sửa doc TRƯỚC, merge, rồi mới sửa code. Không bao giờ đổi contract âm thầm trong PR tính năng.

## 1. Quy ước HTTP

- Base URL: `http://localhost:8080/api` (frontend: `NEXT_PUBLIC_API_BASE_URL`).
- Auth: header `Authorization: Bearer <JWT>`. JWT claims: `sub` = userId (string), `role` = `listener` | `admin`, `username`.
  Trạng thái **artist không nằm trong JWT** (vì tạo artist profile xong không cần đăng nhập lại) — backend kiểm tra qua `CatalogQueryApi.isArtist(userId)`.
- JSON camelCase. Thời gian: ISO-8601 không timezone (`2026-12-14T09:30:00`), giờ Asia/Ho_Chi_Minh. Thời lượng: **giây** (int).
- Phân trang: query `page` (từ 0), `size` (mặc định 20, tối đa 100) → `PageResponse<T>`.
- Mã trạng thái: 200 đọc/sửa · 201 tạo mới (trả object) · 204 không body · 400 validate · 401 chưa đăng nhập · 403 sai quyền · 404 không thấy (kể cả item đã bị gỡ khi listener xem) · 409 vi phạm business rule/trùng.
- Item đã bị admin gỡ (`removed_time IS NOT NULL`): **ẩn hoàn toàn** khỏi mọi API listener/artist (Rule 28), chỉ API `/api/admin/**` thấy.

## 2. Kiểu dữ liệu dùng chung

Định nghĩa TypeScript là chuẩn; Java dùng `record` cùng tên, cùng field.

```ts
// common — owner [SHARED]  (backend: common/dto, frontend: types/common.ts)
interface ErrorResponse { status: number; code: string; message: string; timestamp: string }
interface PageResponse<T> { items: T[]; page: number; size: number; totalItems: number; totalPages: number }

// catalog — owner [Linh]  (backend: catalog/api/dto, frontend: types/catalog.ts)
interface ArtistSummary { id: number; name: string; avatarUrl: string | null }
interface ArtistCredit  { id: number; name: string; role: "main" | "featured" }
interface AlbumRef      { id: number; title: string }
interface GenreDto      { id: number; name: string }
interface SongSummary {
  id: number; title: string; durationSec: number;
  coverUrl: string | null;          // ảnh bài, fallback ảnh album
  audioUrl: string;                  // URL phát được ngay (presigned, hạn >= 1h)
  album: AlbumRef | null;            // null = single (Rule 6)
  artists: ArtistCredit[];           // main đứng đầu (Rule 9)
  uploadedTime: string;
}
interface AlbumSummary { id: number; title: string; coverUrl: string | null; artist: ArtistSummary; songCount: number }

// user — owner [Hoàng Anh]  (backend: user/api/dto, frontend: types/user.ts)
interface UserSummary { id: number; username: string }
```

Module khác **trả nguyên** `SongSummary`/`ArtistSummary`/`UserSummary` lấy từ `api/` của owner, không tự định nghĩa lại.

### Mã lỗi (`ErrorResponse.code`) — enum `common.exception.ErrorCode`

`VALIDATION_FAILED`, `UNAUTHORIZED`, `FORBIDDEN`, `NOT_FOUND`, `USERNAME_TAKEN`, `EMAIL_TAKEN`, `BAD_CREDENTIALS`,
`ALREADY_ARTIST`, `ADMIN_CANNOT_BE_ARTIST`, `NOT_AN_ARTIST`, `INVALID_AUDIO`, `DURATION_OUT_OF_RANGE`,
`GENRE_REQUIRED`, `GENRE_IN_USE`, `GENRE_NAME_TAKEN`, `SONG_ALREADY_IN_PLAYLIST`, `INVALID_PLAYLIST_ORDER`,
`INVALID_PLAY`, `STORAGE_ERROR`, `INTERNAL_ERROR`.
Thêm mã mới = PR `shared:` nhỏ (1 dòng enum + 1 dòng ở đây).

## 3. Interface gọi chéo module (Java) — chỉ được gọi qua đây

```java
// [Hoàng Anh] security
public record CurrentUser(int id, String username, String role) { boolean isAdmin(); }
public interface CurrentUserProvider {           // inject vào controller/service
    CurrentUser require();                        // 401 nếu chưa đăng nhập
    Optional<CurrentUser> find();                 // endpoint public có thể biết user
    int requireArtist();                          // trả artistId (= userId), 403 NOT_AN_ARTIST nếu không phải artist
    void requireAdmin();
}

// [Hoàng Anh] user.api
public interface UserQueryApi {
    Optional<UserSummary> findById(int userId);
    Map<Integer, UserSummary> findByIds(Collection<Integer> userIds);
}

// [Hoàng Anh] library.api
public interface FollowQueryApi {
    long countFollowers(int artistId);
    boolean isFollowing(int userId, int artistId);
}

// [Linh] catalog.api
public interface CatalogQueryApi {
    boolean isArtist(int userId);
    Optional<SongSummary> findSong(int songId);                    // empty nếu không tồn tại hoặc đã gỡ
    Map<Integer, SongSummary> findSongs(Collection<Integer> songIds); // bỏ qua id đã gỡ, giữ nguyên thứ tự không đảm bảo
    Optional<Integer> findDurationSec(int songId);                 // cho playback kiểm tra Rule 12-13
    Map<Integer, ArtistSummary> findArtists(Collection<Integer> artistIds);
}
public interface CatalogModerationApi {   // Linh implement, Hoàng Anh (admin) gọi
    PageResponse<AdminSongRow>   listSongs(String q, Boolean removed, int page, int size);
    PageResponse<AdminAlbumRow>  listAlbums(String q, Boolean removed, int page, int size);
    PageResponse<AdminArtistRow> listArtists(String q, Boolean removed, int page, int size);
    void updateSong(int songId, String title, List<Integer> genreIds);
    void updateAlbum(int albumId, String title);
    void updateArtist(int artistId, String artistName);
    void removeSong(int songId, int adminId);   void restoreSong(int songId);     // Rule 28
    void removeAlbum(int albumId, int adminId); void restoreAlbum(int albumId);
    void removeArtist(int artistId, int adminId); void restoreArtist(int artistId);
    List<GenreAdminRow> listGenres();
    GenreDto createGenre(String name); GenreDto renameGenre(int genreId, String name);
    void deleteGenre(int genreId);              // 409 GENRE_IN_USE (Rule 11)
}

// [Tuấn Anh] playback.api
public interface PlaybackQueryApi {
    Map<Integer, Long> countStreams(Collection<Integer> songIds); // play có second_listened >= 15, mọi thời gian
}
```

Admin row records (owner Linh, `catalog/api/dto`):
`AdminSongRow(SongSummary song, List<GenreDto> genres, Integer removedBy, String removedTime)`,
`AdminAlbumRow(AlbumSummary album, Integer removedBy, String removedTime)`,
`AdminArtistRow(ArtistSummary artist, String username, Integer removedBy, String removedTime)`,
`GenreAdminRow(int id, String name, long songCount)`.

## 4. Contract frontend dùng chéo

| Export | Owner | Chữ ký |
|---|---|---|
| `components/catalog/SongRow` | Linh | `{ song: SongSummary; index?: number; queue?: SongSummary[]; actions?: React.ReactNode }` — click = `usePlayer().play(song, queue)` |
| `components/catalog/SongCard`, `AlbumCard`, `ArtistCard` | Linh | `{ song }` / `{ album }` / `{ artist }` |
| `components/library/LikeButton` | Hoàng Anh | `{ songId: number }` — tự lấy/đổi trạng thái |
| `components/library/AddToPlaylistButton` | Hoàng Anh | `{ songId: number }` |
| `components/library/FollowButton` | Hoàng Anh | `{ artistId: number; initialCount?: number }` |
| `hooks/usePlayer` | Tuấn Anh | `{ current: SongSummary \| null; queue: SongSummary[]; isPlaying: boolean; play(song, queue?): void; pause(): void; resume(): void; next(): void }` |
| `hooks/useAuth` | Hoàng Anh | `{ user: MeResponse \| null; loading: boolean; login(...); logout(); refresh() }` |
| `components/stats/StatCard`, `components/charts/ChartTable` | Tuấn Anh | `{ label; value; hint? }` / `{ chart: ChartResponse }` |

Ví dụ ghép: trang playlist (Hoàng Anh) render `<SongRow song={s} queue={songs} actions={<LikeButton songId={s.id} />} />`.
