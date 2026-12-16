// Owner: Tuan Anh · Contract: docs/api/chart.md
// [DEPENDENCY]: Cần import từ @/types/catalog và @/types/user (đang chờ S1-L-01, S1-HA-01)
import type { ArtistSummary, SongSummary } from "@/types/catalog";
import type { UserSummary } from "@/types/user";

export type ChartType = "song" | "artist" | "listener";
export type ChartPeriod = "last_7_days" | "current_month" | "all_time";
export type Movement = "up" | "down" | "same" | "new";

export interface ChartEntry {
  rank: number;
  previousRank: number | null;
  movement: Movement;
  totalStream: number;
  distinctListener: number | null;
  totalListeningTime: number;
  reachedTime: string;
  song?: SongSummary;
  artist?: ArtistSummary;
  user?: UserSummary;
}

export interface ChartResponse {
  chartId: number;
  type: ChartType;
  period: ChartPeriod;
  generatedTime: string;
  entries: ChartEntry[];
}

export interface ChartLatestResponse {
  generatedTime: string | null;
}