// Owner: Tuấn Anh · Contract: docs/api/stats.md
import { http } from "@/services/http";
import type { 
  ListenerSummary, TimeBucket, 
  ArtistOverview, ArtistSongStat, HourBucket, FollowerItem 
} from "@/types/stats";
import type { PlayHistoryItem } from "@/types/playback";
import type { Page } from "@/types/common";

export const statsService = {
  // Listener stats
  history: (from?: string, to?: string, page = 0, size = 20) => {
    const params = new URLSearchParams();
    if (from) params.set("from", from);
    if (to) params.set("to", to);
    params.set("page", String(page));
    params.set("size", String(size));
    return http<Page<PlayHistoryItem>>(`/stats/me/history?${params}`);
  },

  summary: (period = "last_7_days") =>
    http<ListenerSummary>(`/stats/me/summary?period=${period}`),

  listeningTime: (granularity: "day" | "week" | "month" = "day", from?: string, to?: string) => {
    const params = new URLSearchParams({ granularity });
    if (from) params.set("from", from);
    if (to) params.set("to", to);
    return http<TimeBucket[]>(`/stats/me/listening-time?${params}`);
  },

  // Artist stats
  artistOverview: (period = "last_7_days") =>
    http<ArtistOverview>(`/stats/artist/overview?period=${period}`),

  artistSongs: (period = "last_7_days") =>
    http<ArtistSongStat[]>(`/stats/artist/songs?period=${period}`),

  artistStreamsByHour: (period = "last_7_days") =>
    http<HourBucket[]>(`/stats/artist/streams-by-hour?period=${period}`),

  artistFollowers: (page = 0, size = 20) => {
    const params = new URLSearchParams();
    params.set("page", String(page));
    params.set("size", String(size));
    return http<Page<FollowerItem>>(`/stats/artist/followers?${params}`);
  },

  // Admin stats
  adminOverview: () =>
    http<import("@/types/stats").AdminOverview>("/admin/stats/overview"),

  adminStreamsPerDay: (from: string, to: string) =>
    http<import("@/types/stats").DayBucket[]>(`/admin/stats/streams-per-day?from=${from}&to=${to}`),

  adminTopSongs: (from: string, to: string, limit = 10) =>
    http<import("@/types/stats").TopSongAdmin[]>(`/admin/stats/top-songs?from=${from}&to=${to}&limit=${limit}`),

  adminRecentPlays: (limit = 50) =>
    http<import("@/types/stats").RecentPlay[]>(`/admin/stats/recent-plays?limit=${limit}`),

  adminArtistFollowers: (page = 0, size = 20) => {
    const params = new URLSearchParams();
    params.set("page", String(page));
    params.set("size", String(size));
    return http<import("@/types/common").Page<import("@/types/stats").ArtistFollowerStat>>(`/admin/stats/artists/followers?${params}`);
  },

  adminArtistFollowerDetail: (artistId: number, page = 0, size = 20) => {
    const params = new URLSearchParams();
    params.set("page", String(page));
    params.set("size", String(size));
    return http<import("@/types/common").Page<import("@/types/stats").FollowerItem>>(`/admin/stats/artists/${artistId}/followers?${params}`);
  },
};
