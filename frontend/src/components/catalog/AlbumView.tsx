"use client";
// Owner: [Linh] — US-10-AC2: bấm phát thì cả album thành queue theo thứ tự.
import { EmptyState } from "@/components/ui/EmptyState";
import { AlbumHeader } from "@/components/catalog/AlbumHeader";
import { PlayAllButton } from "@/components/catalog/PlayAllButton";
import { QueryView } from "@/components/catalog/QueryView";
import { DetailSkeleton } from "@/components/catalog/Skeletons";
import { TrackList } from "@/components/catalog/TrackList";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

export function AlbumView({ albumId }: { albumId: string }) {
  const query = useCatalogQuery(`album-${albumId}`, () => catalogService.album(Number(albumId)));
  return (
    <QueryView query={query} loading={<DetailSkeleton />}>
      {(album) => (
        <div className="flex flex-col gap-8">
          <AlbumHeader album={album} actions={<PlayAllButton songs={album.songs} label="Phát album" />} />
          {album.songs.length === 0 ? <EmptyState title="Album chưa có bài hát nào" /> : <TrackList songs={album.songs} />}
        </div>
      )}
    </QueryView>
  );
}
