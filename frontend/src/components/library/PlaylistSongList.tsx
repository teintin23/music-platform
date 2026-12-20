"use client";
// Owner: [Hoàng Anh] — bài trong playlist. Chủ playlist thấy nút lên/xuống (Rule 16) và gỡ bài.

import { ArrowDown, ArrowUp, X } from "lucide-react";
import { SongRow } from "@/components/catalog/SongRow";
import { IconButton } from "@/components/ui/IconButton";
import { AddToPlaylistButton } from "@/components/library/AddToPlaylistButton";
import { LikeButton } from "@/components/library/LikeButton";
import type { PlaylistSongItem } from "@/types/library";

export interface PlaylistSongListProps {
  items: PlaylistSongItem[];
  /** Có = chủ playlist: hiện nút sắp xếp và gỡ bài. */
  onMove?: (index: number, delta: -1 | 1) => void;
  onRemove?: (songId: number) => void;
  busy?: boolean;
}

export function PlaylistSongList({ items, onMove, onRemove, busy }: PlaylistSongListProps) {
  const queue = items.map((i) => i.song);
  return (
    <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
      {items.map((item, i) => (
        <SongRow key={item.song.id} song={item.song} index={i} queue={queue}
                 actions={
                   <>
                     <LikeButton songId={item.song.id} />
                     {onMove ? (
                       <>
                         <IconButton aria-label={`Đưa ${item.song.title} lên`} disabled={busy || i === 0}
                                     onClick={() => onMove(i, -1)} className="disabled:opacity-30">
                           <ArrowUp className="h-4 w-4" strokeWidth={1.75} />
                         </IconButton>
                         <IconButton aria-label={`Đưa ${item.song.title} xuống`} disabled={busy || i === items.length - 1}
                                     onClick={() => onMove(i, 1)} className="disabled:opacity-30">
                           <ArrowDown className="h-4 w-4" strokeWidth={1.75} />
                         </IconButton>
                         <IconButton aria-label={`Gỡ ${item.song.title} khỏi playlist`} disabled={busy}
                                     onClick={() => onRemove?.(item.song.id)}>
                           <X className="h-4 w-4" strokeWidth={1.75} />
                         </IconButton>
                       </>
                     ) : (
                       <AddToPlaylistButton songId={item.song.id} />
                     )}
                   </>
                 } />
      ))}
    </div>
  );
}
