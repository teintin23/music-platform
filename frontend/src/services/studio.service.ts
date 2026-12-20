// Owner: [Linh] — docs/api/catalog.md (Studio)
import { http } from "@/services/http";
import type {
  AlbumSummary, ArtistSummary, CreateArtistProfileRequest, SongDetail, SongUploadData, StudioSong, UpdateSongRequest,
} from "@/types/catalog";

/** Bỏ qua field không có giá trị: backend hiểu là giữ nguyên. */
function form(fields: Record<string, string | File | null | undefined>): FormData {
  const data = new FormData();
  for (const [name, value] of Object.entries(fields)) {
    if (value != null) data.append(name, value);
  }
  return data;
}

export const studioService = {
  createProfile: (body: CreateArtistProfileRequest) =>
    http<ArtistSummary>("/studio/profile", { method: "POST", body: JSON.stringify(body) }),
  profile: () => http<ArtistSummary>("/studio/profile"),
  updateProfile: (fields: { artistName?: string; avatar?: File | null }) =>
    http<ArtistSummary>("/studio/profile", { method: "PATCH", body: form(fields) }),

  songs: () => http<StudioSong[]>("/studio/songs"),
  uploadSong: (data: SongUploadData, file: File, cover?: File | null) => {
    const body = form({ file, cover });
    body.append("data", new Blob([JSON.stringify(data)], { type: "application/json" }));
    return http<SongDetail>("/studio/songs", { method: "POST", body });
  },
  updateSong: (id: number, body: UpdateSongRequest) =>
    http<SongDetail>(`/studio/songs/${id}`, { method: "PATCH", body: JSON.stringify(body) }),

  albums: () => http<AlbumSummary[]>("/studio/albums"),
  createAlbum: (fields: { title: string; cover?: File | null }) =>
    http<AlbumSummary>("/studio/albums", { method: "POST", body: form(fields) }),
  updateAlbum: (id: number, fields: { title?: string; cover?: File | null }) =>
    http<AlbumSummary>(`/studio/albums/${id}`, { method: "PATCH", body: form(fields) }),
};
