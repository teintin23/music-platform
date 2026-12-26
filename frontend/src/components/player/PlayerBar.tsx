"use client";
// Owner: Tuan Anh · Contract: docs/api/README.md §4
// Renders only when a song is loaded. Fixed to bottom of viewport.

import { usePlayer } from "@/hooks/usePlayer";
import { ProgressBar } from "./ProgressBar";

function PlayIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
      <path d="M8 5v14l11-7z" />
    </svg>
  );
}
function PauseIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
      <path d="M6 4h4v16H6zM14 4h4v16h-4z" />
    </svg>
  );
}
function NextIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
      <path d="M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z" />
    </svg>
  );
}

export function PlayerBar() {
  const { current, isPlaying, currentTime, duration, pause, resume, next, seek, queue } = usePlayer();

  if (!current) {
    return <div className="h-20 shrink-0" aria-hidden />;
  }

  const artists = current.artists.map((a) => a.name).join(", ");

  return (
    <div className="h-20 shrink-0 border-t border-zinc-800 bg-zinc-950 px-4 flex items-center gap-4">
      {/* Song info */}
      <div className="flex items-center gap-3 min-w-0 w-1/4">
        {current.coverUrl ? (
          // eslint-disable-next-line @next/next/no-img-element
          <img
            src={current.coverUrl}
            alt={current.title}
            className="w-12 h-12 rounded object-cover"
          />
        ) : (
          <div className="w-12 h-12 rounded bg-zinc-800" />
        )}
        <div className="min-w-0">
          <div className="text-sm font-medium text-white truncate">{current.title}</div>
          <div className="text-xs text-zinc-400 truncate">{artists}</div>
        </div>
      </div>

      {/* Controls + progress */}
      <div className="flex-1 flex flex-col items-center gap-1">
        <div className="flex items-center gap-4">
          <button
            onClick={resume}
            disabled={isPlaying}
            className="text-zinc-400 hover:text-white disabled:opacity-30"
            aria-label="Play"
          >
            <PlayIcon />
          </button>
          <button
            onClick={pause}
            disabled={!isPlaying}
            className="text-white hover:text-zinc-300 disabled:opacity-30"
            aria-label="Pause"
          >
            <PauseIcon />
          </button>
          <button
            onClick={next}
            className="text-zinc-400 hover:text-white"
            aria-label="Next"
          >
            <NextIcon />
          </button>
        </div>
        <ProgressBar current={currentTime} total={duration} onSeek={seek} />
      </div>

      {/* Queue indicator */}
      <div className="w-1/4 flex justify-end text-xs text-zinc-500">
        {queue.length > 1 && <span>Queue: {queue.length} songs</span>}
      </div>
    </div>
  );
}