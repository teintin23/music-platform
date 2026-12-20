// Owner: [Hoàng Anh] — docs/api/admin.md. Mọi endpoint chỉ cho role admin.
import { http } from "@/services/http";
import type { Page } from "@/types/common";
import type { GenreDto } from "@/types/catalog";
import type { ArtistFollowerStat, DayBucket, FollowerItem } from "@/types/stats";
import type {
  AdminAlbumRow, AdminPlatformOverview, AdminArtistRow, AdminSongRow, GenreAdminRow, GenreRequest,
  UpdateAlbumAdminRequest, UpdateArtistAdminRequest, UpdateSongAdminRequest,
} from "@/types/admin";

export type CatalogKind = "songs" | "albums" | "artists";

export interface CatalogQuery {
  q?: string;
  /** true = chỉ đã gỡ, false = chỉ đang hiện, undefined = tất cả (US-12-AC2) */
  removed?: boolean;
  page?: number;
  size?: number;
}

function qs({ q, removed, page = 0, size = 20 }: CatalogQuery): string {
  const p = new URLSearchParams({ page: String(page), size: String(size) });
  if (q?.trim()) p.set("q", q.trim());
  if (removed !== undefined) p.set("removed", String(removed));
  return p.toString();
}

const json = (body: unknown) => JSON.stringify(body);

export const adminService = {
  listSongs: (query: CatalogQuery) => http<Page<AdminSongRow>>(`/admin/catalog/songs?${qs(query)}`),
  listAlbums: (query: CatalogQuery) => http<Page<AdminAlbumRow>>(`/admin/catalog/albums?${qs(query)}`),
  listArtists: (query: CatalogQuery) => http<Page<AdminArtistRow>>(`/admin/catalog/artists?${qs(query)}`),

  updateSong: (id: number, body: UpdateSongAdminRequest) =>
    http<void>(`/admin/catalog/songs/${id}`, { method: "PATCH", body: json(body) }),
  updateAlbum: (id: number, body: UpdateAlbumAdminRequest) =>
    http<void>(`/admin/catalog/albums/${id}`, { method: "PATCH", body: json(body) }),
  updateArtist: (id: number, body: UpdateArtistAdminRequest) =>
    http<void>(`/admin/catalog/artists/${id}`, { method: "PATCH", body: json(body) }),

  /** Gỡ (Rule 28): backend ghi removed_by = admin hiện tại, removed_time = now. */
  remove: (kind: CatalogKind, id: number) => http<void>(`/admin/catalog/${kind}/${id}/remove`, { method: "POST" }),
  restore: (kind: CatalogKind, id: number) => http<void>(`/admin/catalog/${kind}/${id}/restore`, { method: "POST" }),

  listGenres: () => http<GenreAdminRow[]>("/admin/genres"),
  createGenre: (body: GenreRequest) => http<GenreDto>("/admin/genres", { method: "POST", body: json(body) }),
  renameGenre: (id: number, body: GenreRequest) =>
    http<GenreDto>(`/admin/genres/${id}`, { method: "PATCH", body: json(body) }),
  /** 409 GENRE_IN_USE nếu còn bài dùng (Rule 11). */
  deleteGenre: (id: number) => http<void>(`/admin/genres/${id}`, { method: "DELETE" }),

  // Dashboard — API của Tuấn Anh, contract docs/api/stats.md (Rules 20, 26).
  // from, to: ngày-giờ local "YYYY-MM-DDTHH:mm:ss" (API thật ở #24 nhận date-time).
  overview: (from: string, to: string) =>
    http<AdminPlatformOverview>(`/admin/stats/overview?from=${from}&to=${to}`),
  /** Backend trả đủ mọi ngày trong khoảng, ngày không có stream là 0 (US-17-AC2). */
  streamsPerDay: (from: string, to: string) =>
    http<DayBucket[]>(`/admin/stats/streams-per-day?from=${from}&to=${to}`),
  artistFollowerStats: (page = 0, size = 20) =>
    http<Page<ArtistFollowerStat>>(`/admin/stats/artists/followers?page=${page}&size=${size}`),
  artistFollowers: (artistId: number, page = 0, size = 20) =>
    http<Page<FollowerItem>>(`/admin/stats/artists/${artistId}/followers?page=${page}&size=${size}`),
};
