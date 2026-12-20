"use client";
// Owner: [Linh] — US-05: banner bài mới nhất + 20 bài mới phát hành (Rule 10).
import { Music } from "lucide-react";
import { EmptyState } from "@/components/ui/EmptyState";
import { HeroBanner } from "@/components/ui/HeroBanner";
import { SectionHeader } from "@/components/ui/SectionHeader";
import { PlayAllButton } from "@/components/catalog/PlayAllButton";
import { QueryView } from "@/components/catalog/QueryView";
import { SongListSkeleton } from "@/components/catalog/Skeletons";
import { TrackList } from "@/components/catalog/TrackList";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

/** children: phần nằm giữa banner và danh sách bài. */
export function NewestReleases({ children }: { children?: React.ReactNode }) {
  const query = useCatalogQuery("newest", () => catalogService.newestSongs());
  const latest = query.data?.items[0];
  return (
    <>
      {latest && (
        <HeroBanner badge="Mới phát hành" title={latest.title} imageUrl={latest.coverUrl}
                    description={latest.artists.map((a) => a.name).join(", ")}
                    actions={<PlayAllButton songs={query.data?.items ?? []} label="Phát ngay" />} />
      )}
      {children}
      <section>
        <SectionHeader title="Mới phát hành" />
        <QueryView query={query} loading={<SongListSkeleton />}>
          {(page) => page.items.length === 0
            ? <EmptyState icon={Music} title="Chưa có bài hát nào" description="Bài mới đăng sẽ hiện ở đây." />
            : <TrackList songs={page.items} />}
        </QueryView>
      </section>
    </>
  );
}
