"use client";
// Owner: [Linh] — contract: docs/api/README.md §4.
import { Play } from "lucide-react";
import { MediaCard } from "@/components/ui/MediaCard";
import { usePlayer } from "@/hooks/usePlayer";
import type { SongSummary } from "@/types/catalog";

export function SongCard({ song }: { song: SongSummary }) {
  const { play } = usePlayer();
  return (
    <MediaCard
      title={song.title}
      subtitle={song.artists.map((a) => a.name).join(", ")}
      imageUrl={song.coverUrl}
      onClick={() => play(song)}
      // Cả thẻ đã là <button>, nên đây chỉ là hình, không phải nút lồng trong nút
      overlay={
        <span aria-hidden className="flex h-10 w-10 items-center justify-center rounded-full bg-accent text-white">
          <Play className="h-4 w-4 fill-current" strokeWidth={1.75} />
        </span>
      }
    />
  );
}
