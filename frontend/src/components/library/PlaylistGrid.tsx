// Owner: [Hoàng Anh] — lưới playlist (trang /library, playlist public của người khác).
import { MediaCard } from "@/components/ui/MediaCard";
import type { PlaylistSummary } from "@/types/library";

export function playlistSubtitle(p: PlaylistSummary) {
  return `${p.isPublic ? "Công khai" : "Riêng tư"} · ${p.songCount} bài`;
}

export function PlaylistGrid({ playlists }: { playlists: PlaylistSummary[] }) {
  return (
    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
      {playlists.map((p) => (
        <MediaCard key={p.id} href={`/playlists/${p.id}`} title={p.name} subtitle={playlistSubtitle(p)} imageUrl={p.coverUrl} />
      ))}
    </div>
  );
}
