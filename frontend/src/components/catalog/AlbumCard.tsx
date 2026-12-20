// Owner: [Linh] — contract: docs/api/README.md §4.
import { MediaCard } from "@/components/ui/MediaCard";
import type { AlbumSummary } from "@/types/catalog";

export function AlbumCard({ album }: { album: AlbumSummary }) {
  return (
    <MediaCard href={`/albums/${album.id}`} title={album.title} imageUrl={album.coverUrl}
               subtitle={`${album.artist.name} · ${album.songCount} bài`} />
  );
}
