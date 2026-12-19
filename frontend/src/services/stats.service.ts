// Owner: Tuấn Anh · Contract: docs/api/stats.md
import { http } from "@/services/http";
import type { ListenerSummary, TimeBucket } from "@/types/stats";
import type { PlayHistoryItem } from "@/types/playback";
import type { Page } from "@/types/common";

export const statsService = {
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

  listeningTime: (granularity: "day" | "week" | "month" = "day",
                  from?: string, to?: string) => {
    const params = new URLSearchParams({ granularity });
    if (from) params.set("from", from);
    if (to) params.set("to", to);
    return http<TimeBucket[]>(`/stats/me/listening-time?${params}`);
  },
};
