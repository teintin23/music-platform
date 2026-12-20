"use client";
// Owner: [Linh] — contract: docs/api/README.md §4. Bấm vào hàng = usePlayer().play(song, queue).
import Link from "next/link";
import { Fragment } from "react";
import { Artwork } from "@/components/ui/Artwork";
import { formatDuration } from "@/components/catalog/formatDuration";
import { usePlayer } from "@/hooks/usePlayer";
import { cn } from "@/lib/cn";
import type { ArtistCredit, SongSummary } from "@/types/catalog";

export interface SongRowProps {
  song: SongSummary;
  /** Bắt đầu từ 0; hiện thành số thứ tự 01, 02… */
  index?: number;
  queue?: SongSummary[];
  /** Nút phía cuối hàng, vd LikeButton */
  actions?: React.ReactNode;
}

const LINK = "relative z-10 transition-colors duration-200 hover:text-ink hover:underline";

function ArtistLinks({ artists }: { artists: ArtistCredit[] }) {
  return artists.map((a, i) => (
    <Fragment key={a.id}>
      {i > 0 && ", "}
      <Link href={`/artists/${a.id}`} className={LINK}>{a.name}</Link>
    </Fragment>
  ));
}

export function SongRow({ song, index, queue, actions }: SongRowProps) {
  const { current, play } = usePlayer();
  const active = current?.id === song.id;
  return (
    // Nút tên bài phủ cả hàng (after:inset-0); link và actions nằm trên lớp phủ đó (z-10).
    <div
      className={cn(
        "relative grid grid-cols-[2rem_minmax(0,1fr)_auto] items-center gap-3 rounded-lg px-2 py-1.5 transition-colors duration-200 hover:bg-surface active:bg-surface-hover",
        "md:grid-cols-[2rem_minmax(0,2fr)_minmax(0,1.2fr)_minmax(0,1.2fr)_3rem_auto]",
        active && "bg-surface",
      )}
    >
      <span className="text-center text-[13px] text-ink-muted tabular-nums">
        {index !== undefined && String(index + 1).padStart(2, "0")}
      </span>
      <div className="flex min-w-0 items-center gap-3">
        <Artwork src={song.coverUrl} alt="" seed={song.title} className="h-9 w-9 shrink-0" />
        <div className="min-w-0">
          <button
            type="button"
            onClick={() => play(song, queue)}
            aria-label={`Phát ${song.title}`}
            className={cn(
              "block max-w-full truncate text-left text-sm font-medium after:absolute after:inset-0 after:rounded-lg",
              "focus-visible:outline-none focus-visible:after:outline-2 focus-visible:after:outline-accent",
              active ? "text-indigo-300" : "text-ink",
            )}
          >
            {song.title}
          </button>
          <p className="truncate text-xs text-ink-soft md:hidden"><ArtistLinks artists={song.artists} /></p>
        </div>
      </div>
      <span className="hidden truncate text-[13px] text-ink-soft md:block"><ArtistLinks artists={song.artists} /></span>
      <span className="hidden truncate text-[13px] text-ink-soft md:block">
        {song.album ? <Link href={`/albums/${song.album.id}`} className={LINK}>{song.album.title}</Link> : "Single"}
      </span>
      <span className="hidden text-right text-[13px] text-ink-muted tabular-nums md:block">{formatDuration(song.durationSec)}</span>
      <div className="relative z-10 flex items-center justify-end gap-1">{actions}</div>
    </div>
  );
}
