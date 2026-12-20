// Owner: [Linh] — khớp docs/api/README.md §2, catalog.md, search.md.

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
  /** Ảnh bài, không có thì ảnh album */
  coverUrl: string | null;
  /** URL phát được ngay (presigned, hạn 1 giờ) */
  audioUrl: string;
  /** null = single (Rule 6) */
  album: AlbumRef | null;
  /** main đứng đầu (Rule 9) */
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

export interface SongDetail extends SongSummary {
  genres: GenreDto[];
}

export interface GenreWithCount extends GenreDto {
  songCount: number;
}

export interface ArtistDetail extends ArtistSummary {
  followerCount: number;
  albums: AlbumSummary[];
  singles: SongSummary[];
  appearsOn: SongSummary[];
}

export interface AlbumDetail extends AlbumSummary {
  songs: SongSummary[];
}

export interface SearchResponse {
  songs: SongSummary[];
  artists: ArtistSummary[];
  albums: AlbumSummary[];
}

// --- studio ---

export interface CreateArtistProfileRequest {
  artistName: string;
}

export interface StudioSong extends SongDetail {
  streamCount: number;
}

export interface SongUploadData {
  title: string;
  durationSec: number;
  genreIds: number[];
  albumId?: number | null;
  featuredArtistIds?: number[];
}

/** Không gửi field = giữ nguyên; albumId: null = bỏ khỏi album. */
export interface UpdateSongRequest {
  title?: string;
  genreIds?: number[];
  albumId?: number | null;
  featuredArtistIds?: number[];
}
