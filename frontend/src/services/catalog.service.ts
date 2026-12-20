// Owner: [Linh] — docs/api/catalog.md (Public)
import { http } from "@/services/http";
import type { AlbumDetail, ArtistDetail, ArtistSummary, GenreWithCount, SongDetail, SongSummary } from "@/types/catalog";
import type { Page } from "@/types/common";

export const catalogService = {
  newestSongs: (page = 0, size = 20) => http<Page<SongSummary>>(`/catalog/songs/newest?page=${page}&size=${size}`),
  song: (id: number) => http<SongDetail>(`/catalog/songs/${id}`),
  genres: () => http<GenreWithCount[]>("/catalog/genres"),
  genreSongs: (id: number, page = 0, size = 20) =>
    http<Page<SongSummary>>(`/catalog/genres/${id}/songs?page=${page}&size=${size}`),
  artists: (page = 0, size = 20) => http<Page<ArtistSummary>>(`/catalog/artists?page=${page}&size=${size}`),
  artist: (id: number) => http<ArtistDetail>(`/catalog/artists/${id}`),
  album: (id: number) => http<AlbumDetail>(`/catalog/albums/${id}`),
};
