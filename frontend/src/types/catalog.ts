// [STUB] Owner: Linh (S1-L-01). 
// Tạo tạm để unblock S1-TA-01/02. Sẽ được thay thế bằng file thật khi Linh merge PR.
// Contract: docs/api/README.md §2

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