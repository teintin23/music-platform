// Owner: [Hoàng Anh] — docs/api/library.md (Rules 15-18).
import { http } from "@/services/http";
import type { Page } from "@/types/common";
import type {
  CreatePlaylistRequest, FollowedArtist, FollowState, LikedSongItem, PlaylistDetail, PlaylistSongItem,
  PlaylistSummary, UpdatePlaylistRequest,
} from "@/types/library";

const json = (body: unknown) => JSON.stringify(body);

export const libraryService = {
  // ---- playlist ----
  myPlaylists: () => http<PlaylistSummary[]>("/library/playlists"),
  userPlaylists: (userId: number) => http<PlaylistSummary[]>(`/library/users/${userId}/playlists`),
  playlist: (id: number) => http<PlaylistDetail>(`/library/playlists/${id}`),
  createPlaylist: (body: CreatePlaylistRequest) =>
    http<PlaylistSummary>("/library/playlists", { method: "POST", body: json(body) }),
  updatePlaylist: (id: number, body: UpdatePlaylistRequest) =>
    http<PlaylistSummary>(`/library/playlists/${id}`, { method: "PATCH", body: json(body) }),
  deletePlaylist: (id: number) => http<void>(`/library/playlists/${id}`, { method: "DELETE" }),
  /** 409 SONG_ALREADY_IN_PLAYLIST nếu đã có (Rule 16). */
  addSong: (playlistId: number, songId: number) =>
    http<PlaylistSongItem>(`/library/playlists/${playlistId}/songs`, { method: "POST", body: json({ songId }) }),
  removeSong: (playlistId: number, songId: number) =>
    http<void>(`/library/playlists/${playlistId}/songs/${songId}`, { method: "DELETE" }),
  /** songIds = đúng tập bài đang hiện, theo thứ tự mới. */
  reorder: (playlistId: number, songIds: number[]) =>
    http<void>(`/library/playlists/${playlistId}/order`, { method: "PUT", body: json({ songIds }) }),

  // ---- liked (Rule 17) ----
  liked: (page = 0, size = 50) => http<Page<LikedSongItem>>(`/library/liked?page=${page}&size=${size}`),
  likedIds: (songIds: number[]) => http<number[]>(`/library/liked/ids?songIds=${songIds.join(",")}`),
  like: (songId: number) => http<void>(`/library/liked/${songId}`, { method: "PUT" }),
  unlike: (songId: number) => http<void>(`/library/liked/${songId}`, { method: "DELETE" }),

  // ---- follow (Rule 18) ----
  following: () => http<FollowedArtist[]>("/library/following"),
  followState: (artistId: number) => http<FollowState>(`/library/following/${artistId}`),
  follow: (artistId: number) => http<FollowState>(`/library/following/${artistId}`, { method: "PUT" }),
  unfollow: (artistId: number) => http<FollowState>(`/library/following/${artistId}`, { method: "DELETE" }),
};
