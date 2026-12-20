"use client";
// Owner: [Linh] — US-10: trang nghệ sĩ.
import { EmptyState } from "@/components/ui/EmptyState";
import { SectionHeader } from "@/components/ui/SectionHeader";
import { AlbumCard } from "@/components/catalog/AlbumCard";
import { ArtistHeader } from "@/components/catalog/ArtistHeader";
import { CardGrid } from "@/components/catalog/CardGrid";
import { PlayAllButton } from "@/components/catalog/PlayAllButton";
import { QueryView } from "@/components/catalog/QueryView";
import { DetailSkeleton } from "@/components/catalog/Skeletons";
import { TrackList } from "@/components/catalog/TrackList";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

export function ArtistView({ artistId }: { artistId: string }) {
  const query = useCatalogQuery(`artist-${artistId}`, () => catalogService.artist(Number(artistId)));
  return (
    <QueryView query={query} loading={<DetailSkeleton />}>
      {(artist) => (
        <div className="flex flex-col gap-8">
          {/* Nút Theo dõi: thêm <FollowButton artistId initialCount /> vào actions khi S2-HA-02 merge */}
          <ArtistHeader artist={artist} actions={<PlayAllButton songs={[...artist.singles, ...artist.appearsOn]} />} />
          {artist.albums.length > 0 && (
            <section>
              <SectionHeader title="Album" />
              <CardGrid>{artist.albums.map((a) => <AlbumCard key={a.id} album={a} />)}</CardGrid>
            </section>
          )}
          {artist.singles.length > 0 && (
            <section>
              <SectionHeader title="Single" />
              <TrackList songs={artist.singles} />
            </section>
          )}
          {artist.appearsOn.length > 0 && (
            <section>
              <SectionHeader title="Góp mặt trong" />
              <TrackList songs={artist.appearsOn} />
            </section>
          )}
          {artist.albums.length + artist.singles.length + artist.appearsOn.length === 0 && (
            <EmptyState title="Nghệ sĩ chưa có bài hát nào" />
          )}
        </div>
      )}
    </QueryView>
  );
}
