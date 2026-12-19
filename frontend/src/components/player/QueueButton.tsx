"use client";
// Owner: Tuan Anh · Minimal queue indicator for S1.
// Full queue modal can be added later if needed.

import { usePlayer } from "@/hooks/usePlayer";

function QueueIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
      <path d="M3 6h13v2H3zM3 11h13v2H3zM3 16h9v2H3zM16 13v8l6-4z" />
    </svg>
  );
}

export function QueueButton() {
  const { queue } = usePlayer();
  if (queue.length === 0) return null;

  return (
    <button
      className="text-zinc-400 hover:text-white flex items-center gap-1"
      title={`${queue.length} song${queue.length === 1 ? "" : "s"} in queue`}
      aria-label={`Queue: ${queue.length} songs`}
    >
      <QueueIcon />
      <span className="text-xs">{queue.length}</span>
    </button>
  );
}