"use client";
// Owner: Tuan Anh · Contract: docs/api/README.md §4 + docs/api/playback.md
// S1-TA-03: Real implementation with HTMLAudioElement + play reporting (Rule 12).

import {
  createContext,
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
  type ReactNode,
} from "react";
import type { SongSummary } from "@/types/catalog";
import { playbackService } from "@/services/playback.service";
import { API_BASE_URL } from "@/services/http"; 

export interface PlayerContextValue {
  current: SongSummary | null;
  queue: SongSummary[];
  isPlaying: boolean;
  currentTime: number;
  duration: number;
  play: (song: SongSummary, queue?: SongSummary[]) => void;
  pause: () => void;
  resume: () => void;
  next: () => void;
  seek: (seconds: number) => void;
}

export const PlayerContext = createContext<PlayerContextValue | null>(null);

/** Format Date → "2026-12-14T10:00:00" (ISO local, no TZ) per docs/api/playback.md */
function formatLocalISO(d: Date): string {
  const pad = (n: number) => n.toString().padStart(2, "0");
  return (
    `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}` +
    `T${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  );
}

export function PlayerProvider({ children }: { children: ReactNode }) {
  const audioRef = useRef<HTMLAudioElement | null>(null);

  const [current, setCurrent] = useState<SongSummary | null>(null);
  const [queue, setQueue] = useState<SongSummary[]>([]);
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);

  // Tracking refs (survive re-renders, used inside event handlers)
  const secondListenedRef = useRef(0);
  const startedTimeRef = useRef<string | null>(null);
  const lastTickRef = useRef<number>(0);
  const reportedRef = useRef(false);
  const isPlayingRef = useRef(false);

  useEffect(() => {
    isPlayingRef.current = isPlaying;
  }, [isPlaying]);

  // =========================================================================
  // 1. DEFINE CALLBACKS FIRST
  // =========================================================================

  const reportPlay = useCallback(async () => {
    const song = current;
    if (!song || reportedRef.current || !startedTimeRef.current) return;
    reportedRef.current = true;

    const secondListened = Math.max(
      0,
      Math.min(30, Math.round(secondListenedRef.current), song.durationSec),
    );

    if (secondListened <= 0) return;

    try {
      await playbackService.recordPlay({
        songId: song.id,
        startedTime: startedTimeRef.current,
        secondListened,
      });
    } catch (err) {
      console.error("[player] failed to report play:", err);
    }
  }, [current]);

  const startSong = useCallback((song: SongSummary) => {
    const audio = audioRef.current;
    if (!audio) return;

    secondListenedRef.current = 0;
    startedTimeRef.current = formatLocalISO(new Date());
    reportedRef.current = false;
    lastTickRef.current = performance.now();

    setCurrent(song);
    setCurrentTime(0);

    audio.src = song.audioUrl;
    audio.play()
      .then(() => setIsPlaying(true))
      .catch((err) => {
        console.error("[player] play failed:", err);
        setIsPlaying(false);
      });
  }, []);

  const autoNext = useCallback(() => {
    const song = current;
    if (!song) return;
    const idx = queue.findIndex((s) => s.id === song.id);
    const nextSong = queue[idx + 1];
    if (nextSong) {
      startSong(nextSong);
    } else {
      setCurrent(null);
      setIsPlaying(false);
      setCurrentTime(0);
      setDuration(0);
    }
  }, [current, queue, startSong]);

  const reportPlayRef = useRef(reportPlay);
  const autoNextRef = useRef(autoNext);

  useEffect(() => {
    reportPlayRef.current = reportPlay;
  }, [reportPlay]);

  useEffect(() => {
    autoNextRef.current = autoNext;
  }, [autoNext]);

  // =========================================================================
  // 2. EFFECTS
  // =========================================================================

  useEffect(() => {
    const audio = new Audio();
    audio.preload = "metadata";
    audioRef.current = audio;

    const onTimeUpdate = () => {
      setCurrentTime(audio.currentTime);
      if (isPlayingRef.current) {
        const now = performance.now();
        const deltaSec = (now - lastTickRef.current) / 1000;
        if (deltaSec > 0 && deltaSec < 2) {
          secondListenedRef.current += deltaSec;
        }
        lastTickRef.current = now;
      }
    };

    const onLoadedMetadata = () => {
      setDuration(audio.duration || 0);
    };

    const onEnded = async () => {
      setIsPlaying(false);
      await reportPlayRef.current();
      autoNextRef.current();
    };

    audio.addEventListener("timeupdate", onTimeUpdate);
    audio.addEventListener("loadedmetadata", onLoadedMetadata);
    audio.addEventListener("ended", onEnded);

    return () => {
      audio.removeEventListener("timeupdate", onTimeUpdate);
      audio.removeEventListener("loadedmetadata", onLoadedMetadata);
      audio.removeEventListener("ended", onEnded);
      audio.pause();
      audio.src = "";
      audioRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    const onPageHide = () => {
      const song = current;
      if (!song || reportedRef.current || !startedTimeRef.current) return;
      reportedRef.current = true;

      const secondListened = Math.max(
        0,
        Math.min(30, Math.round(secondListenedRef.current), song.durationSec),
      );
      if (secondListened <= 0) return;

      const token = localStorage.getItem("mp_token");
      if (!token) return;

      fetch(`${API_BASE_URL}/plays`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          songId: song.id,
          startedTime: startedTimeRef.current,
          secondListened,
        }),
        keepalive: true,
      }).catch(() => {}); // Silent fail on pagehide
    };

    window.addEventListener("pagehide", onPageHide);
    return () => window.removeEventListener("pagehide", onPageHide);
  }, [current]);

  // =========================================================================
  // 3. PUBLIC API
  // =========================================================================

  const play = useCallback(
    async (song: SongSummary, q?: SongSummary[]) => {
      const token = localStorage.getItem("mp_token");
      if (!token) {
        // eslint-disable-next-line @next/next/no-location-assign-relative-destination
        window.location.assign(`/login?next=${encodeURIComponent(window.location.pathname)}`);
        return;
      }

      const audio = audioRef.current;
      if (audio && current) {
        audio.pause();
        await reportPlay();
      }

      if (q) setQueue(q);
      startSong(song);
    },
    [current, reportPlay, startSong],
  );

  const pause = useCallback(() => {
    audioRef.current?.pause();
    setIsPlaying(false);
  }, []);

  const resume = useCallback(() => {
    const audio = audioRef.current;
    if (!audio) return;
    lastTickRef.current = performance.now();
    audio.play()
      .then(() => setIsPlaying(true))
      .catch((err) => console.error("[player] resume failed:", err));
  }, []);

  const next = useCallback(async () => {
    if (!current) return;
    const audio = audioRef.current;
    if (audio) audio.pause();
    await reportPlay();
    autoNext();
  }, [current, reportPlay, autoNext]);

  const seek = useCallback((seconds: number) => {
    const audio = audioRef.current;
    if (!audio) return;
    audio.currentTime = Math.max(0, Math.min(seconds, duration || Infinity));
    setCurrentTime(audio.currentTime);
  }, [duration]);

  const value = useMemo<PlayerContextValue>(
    () => ({
      current,
      queue,
      isPlaying,
      currentTime,
      duration,
      play,
      pause,
      resume,
      next,
      seek,
    }),
    [current, queue, isPlaying, currentTime, duration, play, pause, resume, next, seek],
  );

  return (
    <PlayerContext.Provider value={value}>{children}</PlayerContext.Provider>
  );
}
