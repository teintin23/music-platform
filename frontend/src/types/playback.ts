// Owner: Tuan Anh · Contract: docs/api/playback.md
// [DEPENDENCY]: Cần import SongSummary từ @/types/catalog (đang chờ S1-L-01 merge)
import type { SongSummary } from "@/types/catalog"; 

export interface RecordPlayRequest {
  songId: number;
  startedTime: string;        // ISO-8601 local
  secondListened: number;     // 0 .. min(30, duration)
}

export interface RecordPlayResponse {
  playId: number;
  isStream: boolean;          // true iff secondListened >= 15 (Rule 13)
}

export interface PlayHistoryItem {
  playId: number;
  startedTime: string;
  secondListened: number;
  isStream: boolean;
  song: SongSummary;
}