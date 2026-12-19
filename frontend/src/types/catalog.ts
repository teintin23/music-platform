// [STUB] Owner: Linh (S1-L-01). Thay bằng file thật khi S1-L-01 merge.
// Thêm tạm để main build được: types/chart.ts, types/playback.ts, types/stats.ts
// và providers/PlayerProvider.tsx (Tuấn Anh) đã import "@/types/catalog".
// Nội dung chép đúng docs/api/README.md §2 (bản trên nhánh tuananh/feat/player).

export interface ArtistSummary {
  id: number;
  name: string;
  avatarUrl: string | null;
}

export interface ArtistCredit {
  id: number;
  name: string;
  role: "main" | "featured";
}

export interface AlbumRef {
  id: number;
  title: string;
}

export interface GenreDto {
  id: number;
  name: string;
}

export interface SongSummary {
  id: number;
  title: string;
  durationSec: number;
  coverUrl: string | null;
  audioUrl: string;
  album: AlbumRef | null;
  artists: ArtistCredit[];
  uploadedTime: string;
}

export interface AlbumSummary {
  id: number;
  title: string;
  coverUrl: string | null;
  artist: ArtistSummary;
  songCount: number;
}