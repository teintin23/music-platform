"use client";
// Owner: Tuan Anh · Contract: docs/api/README.md §4
import { createContext, useCallback, useMemo, useState, type ReactNode } from "react";
// [DEPENDENCY]: Cần import SongSummary từ @/types/catalog
import type { SongSummary } from "@/types/catalog";

export interface PlayerContextValue {
  current: SongSummary | null;
  queue: SongSummary[];
  isPlaying: boolean;
  play: (song: SongSummary, queue?: SongSummary[]) => void;
  pause: () => void;
  resume: () => void;
  next: () => void;
}

export const PlayerContext = createContext<PlayerContextValue | null>(null);

export function PlayerProvider({ children }: { children: ReactNode }) {
  const [current, setCurrent] = useState<SongSummary | null>(null);
  const [queue, setQueue] = useState<SongSummary[]>([]);
  const [isPlaying, setIsPlaying] = useState(false);

  const play = useCallback((song: SongSummary, q?: SongSummary[]) => {
    setCurrent(song);
    if (q) setQueue(q);
    setIsPlaying(true);
    // TODO(S1-TA-03): start HTMLAudioElement, schedule POST /api/plays on stop
  }, []);

  const pause = useCallback(() => setIsPlaying(false), []);
  const resume = useCallback(() => setIsPlaying(true), []);
  const next = useCallback(() => {
    // TODO(S1-TA-03): advance queue, auto-play next, report last play
  }, []);

  const value = useMemo<PlayerContextValue>(
    () => ({ current, queue, isPlaying, play, pause, resume, next }),
    [current, queue, isPlaying, play, pause, resume, next]
  );

  return <PlayerContext.Provider value={value}>{children}</PlayerContext.Provider>;
}