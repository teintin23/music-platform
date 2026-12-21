// Owner: Tuấn Anh · Contract: docs/api/playback.md
import { http } from "@/services/http";

export const playbackService = {
  /** POST /api/plays — ghi lượt nghe (Rule 12-14) */
  recordPlay: (data: { songId: number; startedTime: string; secondListened: number }) =>
    http<{ playId: number }>("/plays", {
      method: "POST",
      body: JSON.stringify(data),
    }),
};