# API — catalog (khám phá + artist workspace)

Owner: **[Linh]** · package `com.musicplatform.catalog` · Spec 2.2, 2.3, 4.3, 4.4 · Rules 1, 4–11, 28

```ts
interface SongDetail   extends SongSummary { genres: GenreDto[] }
interface GenreWithCount extends GenreDto { songCount: number }
interface ArtistDetail extends ArtistSummary {
  followerCount: number;                 // qua FollowQueryApi (Hoàng Anh)
  albums: AlbumSummary[];                // mới nhất trước
  singles: SongSummary[];                // bài không thuộc album, mới nhất trước
  appearsOn: SongSummary[];              // bài mình là featured
}
interface AlbumDetail extends AlbumSummary { songs: SongSummary[] }

// --- studio (artist workspace) ---
interface CreateArtistProfileRequest { artistName: string }                 // 1-100
interface StudioSong extends SongDetail { streamCount: number }             // streamCount qua PlaybackQueryApi (Tuấn Anh)
interface SongUploadData {                                                  // part "data" (application/json)
  title: string;                          // 1-150
  durationSec: number;                    // 15-30, FE đo bằng HTMLAudioElement
  genreIds: number[];                     // >= 1 (Rule 5)
  albumId?: number | null;                // album của chính mình; null = single (Rule 6, 7)
  featuredArtistIds?: number[];           // người upload tự động là main (Rule 8, 9)
}
interface UpdateSongRequest  { title?: string; genreIds?: number[]; albumId?: number | null; featuredArtistIds?: number[] }
interface UpdateAlbumRequest { title: string }
```

### Public (listener, không cần đăng nhập)

| Method | Path | Response | Rule |
|---|---|---|---|
| GET | `/api/catalog/songs/newest?page&size` | `PageResponse<SongSummary>` theo `uploaded_time` giảm dần | 10 |
| GET | `/api/catalog/songs/{id}` | `SongDetail` · 404 nếu đã gỡ | 28 |
| GET | `/api/catalog/genres` | `GenreWithCount[]` theo tên | |
| GET | `/api/catalog/genres/{id}/songs?page&size` | `PageResponse<SongSummary>` | 5 |
| GET | `/api/catalog/artists?page&size` | `PageResponse<ArtistSummary>` theo tên | |
| GET | `/api/catalog/artists/{id}` | `ArtistDetail` | 22 |
| GET | `/api/catalog/albums/{id}` | `AlbumDetail` | 6, 7 |

### Studio (role: artist, kiểm tra bằng `CurrentUserProvider.requireArtist()`)

| Method | Path | Request | Response | Lỗi | Rule |
|---|---|---|---|---|---|
| POST | `/api/studio/profile` | `CreateArtistProfileRequest` | 201 `ArtistSummary` (user giữ nguyên tài khoản) | 409 `ALREADY_ARTIST`, 403 `ADMIN_CANNOT_BE_ARTIST` | 1, 4 |
| GET | `/api/studio/profile` | — | `ArtistSummary` | 403 `NOT_AN_ARTIST` | |
| PATCH | `/api/studio/profile` | multipart: `artistName?` (text), `avatar?` (image/*, <= 2MB) | `ArtistSummary` | | |
| GET | `/api/studio/songs` | — | `StudioSong[]` của mình (main hoặc featured) | | 4.3 |
| POST | `/api/studio/songs` | multipart: `file` (audio/mpeg, <= 10MB), `cover?` (image/*), `data` (`SongUploadData`) | 201 `SongDetail` | 400 `INVALID_AUDIO` / `DURATION_OUT_OF_RANGE` / `GENRE_REQUIRED` | 5–10 |
| PATCH | `/api/studio/songs/{id}` | `UpdateSongRequest` | `SongDetail` (chỉ main artist sửa được) | 403, 404 | 5, 6, 9 |
| GET | `/api/studio/albums` | — | `AlbumSummary[]` của mình | | 7 |
| POST | `/api/studio/albums` | multipart: `title`, `cover?` | 201 `AlbumSummary` | | 7 |
| PATCH | `/api/studio/albums/{id}` | multipart: `title?`, `cover?` | `AlbumSummary` | 403 | 7 |

Upload là 1 transaction: lưu file lên storage → insert `song` + `song_artist` + `song_genre` → commit (trigger deferred kiểm Rule 5, 8, 9). Lỗi DB thì xoá object vừa upload.
Object key: `songs/{uuid}.mp3`, `covers/{uuid}.{ext}`, `avatars/{uuid}.{ext}`; DB lưu **key**, API trả URL presigned.

Quy tắc kiểm tra khi upload / sửa:

- File nhạc phải khai `audio/mpeg` **và** mở đầu bằng thẻ ID3 hoặc frame MPEG Layer III; sai → `INVALID_AUDIO`.
- Ảnh (`cover`, `avatar`): JPEG, PNG, WebP, GIF; cover ≤ 10 MB, avatar ≤ 2 MB; sai → `VALIDATION_FAILED`. Không nhận SVG.
- `genreIds` hoặc `featuredArtistIds` chứa id không tồn tại → `VALIDATION_FAILED`.
- `UpdateSongRequest`: trường không gửi thì giữ nguyên; `albumId: null` chuyển bài thành single.

Java: `catalog.api.CatalogQueryApi`, `CatalogModerationApi` — xem README §3.
`catalog.api.CatalogSearchApi` (module `search` gọi): `searchSongs | searchArtists | searchAlbums(String keyword, int limit)` — so tên không phân biệt hoa thường, bỏ item đã gỡ.
