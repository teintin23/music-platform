# API — admin (kiểm duyệt catalogue)

Owner: **[Hoàng Anh]** (controller/UI) · logic ghi dữ liệu: `catalog.api.CatalogModerationApi` **[Linh implement]**
Package `com.musicplatform.admin` · Spec 2.9, 4.2 · Rules 11, 28 · Tất cả endpoint: role `admin`.

```ts
interface AdminSongRow   { song: SongSummary; genres: GenreDto[]; removedBy: number | null; removedTime: string | null }
interface AdminAlbumRow  { album: AlbumSummary; removedBy: number | null; removedTime: string | null }
interface AdminArtistRow { artist: ArtistSummary; username: string; removedBy: number | null; removedTime: string | null }
interface GenreAdminRow  { id: number; name: string; songCount: number }
interface UpdateSongAdminRequest   { title?: string; genreIds?: number[] }   // genreIds >= 1 phần tử (Rule 5)
interface UpdateAlbumAdminRequest  { title: string }
interface UpdateArtistAdminRequest { artistName: string }
interface GenreRequest { name: string }                                    // 1-50, unique
```

| Method | Path | Request | Response | Lỗi | Rule |
|---|---|---|---|---|---|
| GET | `/api/admin/catalog/songs?q&removed&page&size` | — | `PageResponse<AdminSongRow>` (`removed`: true/false/không truyền = tất cả) | | 28 |
| PATCH | `/api/admin/catalog/songs/{id}` | `UpdateSongAdminRequest` | 204 | 400 `GENRE_REQUIRED`, 404 | 5 |
| POST | `/api/admin/catalog/songs/{id}/remove` | — | 204 (ghi removed_by = admin hiện tại, removed_time = now) | 404 | 28 |
| POST | `/api/admin/catalog/songs/{id}/restore` | — | 204 | 404 | |
| GET | `/api/admin/catalog/albums?q&removed&page&size` | — | `PageResponse<AdminAlbumRow>` | | |
| PATCH | `/api/admin/catalog/albums/{id}` | `UpdateAlbumAdminRequest` | 204 | | |
| POST | `/api/admin/catalog/albums/{id}/remove` · `/restore` | — | 204 | | 28 |
| GET | `/api/admin/catalog/artists?q&removed&page&size` | — | `PageResponse<AdminArtistRow>` | | |
| PATCH | `/api/admin/catalog/artists/{id}` | `UpdateArtistAdminRequest` | 204 | | |
| POST | `/api/admin/catalog/artists/{id}/remove` · `/restore` | — | 204 | | 28 |
| GET | `/api/admin/genres` | — | `GenreAdminRow[]` | | |
| POST | `/api/admin/genres` | `GenreRequest` | 201 `GenreDto` | 409 `GENRE_NAME_TAKEN` | 11 |
| PATCH | `/api/admin/genres/{id}` | `GenreRequest` | `GenreDto` | 409 | 11 |
| DELETE | `/api/admin/genres/{id}` | — | 204 | 409 `GENRE_IN_USE` | 11 |

Gỡ album/artist **không** tự gỡ từng bài; phía catalog lọc: bài thuộc album đã gỡ hoặc main artist đã gỡ cũng bị ẩn với listener.
