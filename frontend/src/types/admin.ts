// Owner: [Hoàng Anh] — khớp docs/api/admin.md.
// Kiểu SongSummary / AlbumSummary / ArtistSummary / GenreDto thuộc types/catalog.ts [Linh] (S1-L-01).
import type { AlbumSummary, ArtistSummary, GenreDto, SongSummary } from "@/types/catalog";

/** removedBy / removedTime khác null = đã bị admin gỡ (Rule 28). */
export interface AdminSongRow {
  song: SongSummary;
  genres: GenreDto[];
  removedBy: number | null;
  removedTime: string | null;
}

export interface AdminAlbumRow {
  album: AlbumSummary;
  removedBy: number | null;
  removedTime: string | null;
}

export interface AdminArtistRow {
  artist: ArtistSummary;
  username: string;
  removedBy: number | null;
  removedTime: string | null;
}

export interface GenreAdminRow {
  id: number;
  name: string;
  songCount: number;
}

/** genreIds nếu có thì >= 1 phần tử (Rule 5). */
export interface UpdateSongAdminRequest {
  title?: string;
  genreIds?: number[];
}

export interface UpdateAlbumAdminRequest {
  title: string;
}

export interface UpdateArtistAdminRequest {
  artistName: string;
}

/** name 1-50, không trùng (Rule 11). */
export interface GenreRequest {
  name: string;
}
