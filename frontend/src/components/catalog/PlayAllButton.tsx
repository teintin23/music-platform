"use client";
// Owner: [Linh] — phát cả danh sách từ bài đầu.
import { Play } from "lucide-react";
import { Button } from "@/components/ui/Button";
import { usePlayer } from "@/hooks/usePlayer";
import type { SongSummary } from "@/types/catalog";

export function PlayAllButton({ songs, label = "Phát tất cả" }: { songs: SongSummary[]; label?: string }) {
  const { play } = usePlayer();
  if (songs.length === 0) return null;
  return (
    <Button onClick={() => play(songs[0], songs)}>
      <Play aria-hidden className="h-4 w-4 fill-current" strokeWidth={1.75} /> {label}
    </Button>
  );
}
