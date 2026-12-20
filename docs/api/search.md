# API — search

Owner: **[Linh]** · package `com.musicplatform.search` · Spec 2.3, 4.4

```ts
interface SearchResponse { songs: SongSummary[]; artists: ArtistSummary[]; albums: AlbumSummary[] }
```

| Method | Path | Quyền | Response | Ghi chú |
|---|---|---|---|---|
| GET | `/api/search?q=late%20bus&limit=10` | public | `SearchResponse` | `q` 1-100 ký tự, so khớp không phân biệt hoa thường (`ILIKE '%q%'`) trên `song.title`, `artist.artist_name`, `album.title`; `limit` mỗi nhóm (mặc định 10, tối đa 50); bỏ item đã gỡ |

Tiếng Việt không dấu ("em be" → "Em Bé"): tuỳ chọn, cần extension `unaccent` trong `init.sql` → PR `shared:` riêng.

`q` được cắt khoảng trắng hai đầu; rỗng hoặc quá 100 ký tự → 400 `VALIDATION_FAILED`. `limit` lớn hơn 50 thì tính là 50. Ký tự `%`, `_` trong `q` được tìm đúng nghĩa đen.
