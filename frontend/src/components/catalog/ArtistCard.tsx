// Owner: [Linh] — contract: docs/api/README.md §4.
import { MediaCard } from "@/components/ui/MediaCard";
import type { ArtistSummary } from "@/types/catalog";

export function ArtistCard({ artist }: { artist: ArtistSummary }) {
  return <MediaCard href={`/artists/${artist.id}`} title={artist.name} subtitle="Nghệ sĩ" imageUrl={artist.avatarUrl} shape="circle" />;
}
