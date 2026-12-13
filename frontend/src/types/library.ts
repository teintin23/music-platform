// Owner: [Hoàng Anh] — khớp docs/api/library.md.
// Kiểu SongSummary / ArtistSummary thuộc types/catalog.ts [Linh] (S1-L-01).
import type { ArtistSummary, SongSummary } from "@/types/catalog";
import type { UserSummary } from "@/types/user";

export interface PlaylistSummary {
  id: number;
  name: string;
  isPublic: boolean;
  songCount: number;
  coverUrl: string | null;
  createdTime: string;
  owner: UserSummary;
}

export interface PlaylistSongItem {
  position: number;
  addedTime: string;
  song: SongSummary;
}

/** Bài sắp theo position. */
export interface PlaylistDetail extends PlaylistSummary {
  songs: PlaylistSongItem[];
}

/** name 1-100; mặc định private (Rule 15). */
export interface CreatePlaylistRequest {
  name: string;
  isPublic?: boolean;
}

export interface UpdatePlaylistRequest {
  name?: string;
  isPublic?: boolean;
}

export interface AddSongRequest {
  songId: number;
}

/** Đúng tập song hiện có trong playlist, theo thứ tự mới (Rule 16). */
export interface ReorderRequest {
  songIds: number[];
}

export interface LikedSongItem {
  likedTime: string;
  song: SongSummary;
}

export interface FollowedArtist {
  artist: ArtistSummary;
  followedTime: string;
}

export interface FollowState {
  following: boolean;
  followerCount: number;
}
