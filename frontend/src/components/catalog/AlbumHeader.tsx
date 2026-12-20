// Owner: [Linh]
import Link from "next/link";
import { Artwork } from "@/components/ui/Artwork";
import type { AlbumDetail } from "@/types/catalog";

export function AlbumHeader({ album, actions }: { album: AlbumDetail; actions?: React.ReactNode }) {
  return (
    <header className="flex flex-col items-center gap-6 text-center sm:flex-row sm:text-left">
      <Artwork src={album.coverUrl} alt={album.title} seed={album.title} className="w-32 shrink-0 md:w-40" />
      <div className="min-w-0">
        <p className="text-[11px] font-semibold tracking-[0.08em] text-ink-muted uppercase">Album</p>
        <h1 className="mt-1 text-[28px] leading-tight font-bold tracking-[-0.02em] break-words text-ink md:text-[32px]">{album.title}</h1>
        <p className="mt-1 text-sm text-ink-soft tabular-nums">
          <Link href={`/artists/${album.artist.id}`} className="font-medium text-ink transition-colors duration-200 hover:underline">
            {album.artist.name}
          </Link>
          {" · "}{album.songCount} bài
        </p>
        {actions && <div className="mt-4 flex flex-wrap justify-center gap-3 sm:justify-start">{actions}</div>}
      </div>
    </header>
  );
}
