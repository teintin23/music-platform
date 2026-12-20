// Owner: [Linh]
import { Artwork } from "@/components/ui/Artwork";
import type { ArtistDetail } from "@/types/catalog";

export interface ArtistHeaderProps {
  artist: ArtistDetail;
  /** Nút Phát, nút Theo dõi */
  actions?: React.ReactNode;
}

export function ArtistHeader({ artist, actions }: ArtistHeaderProps) {
  return (
    <header className="flex flex-col items-center gap-6 text-center sm:flex-row sm:text-left">
      <Artwork src={artist.avatarUrl} alt={artist.name} seed={artist.name} shape="circle" className="w-32 shrink-0 md:w-40" />
      <div className="min-w-0">
        <p className="text-[11px] font-semibold tracking-[0.08em] text-ink-muted uppercase">Nghệ sĩ</p>
        <h1 className="mt-1 text-[28px] leading-tight font-bold tracking-[-0.02em] break-words text-ink md:text-[32px]">{artist.name}</h1>
        <p className="mt-1 text-sm text-ink-soft tabular-nums">{artist.followerCount.toLocaleString("vi-VN")} người theo dõi</p>
        {actions && <div className="mt-4 flex flex-wrap justify-center gap-3 sm:justify-start">{actions}</div>}
      </div>
    </header>
  );
}
