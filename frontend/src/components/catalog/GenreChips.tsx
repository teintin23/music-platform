"use client";
// Owner: [Linh] — danh sách genre ở trang chủ.
import { EmptyState } from "@/components/ui/EmptyState";
import { Pill } from "@/components/ui/Pill";
import { SectionHeader } from "@/components/ui/SectionHeader";
import { QueryView } from "@/components/catalog/QueryView";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

export function GenreChips() {
  const query = useCatalogQuery("genres", catalogService.genres);
  return (
    <section>
      <SectionHeader title="Thể loại" />
      <QueryView query={query} loading={<div className="h-8 animate-pulse rounded-full bg-surface" />}>
        {(genres) => genres.length === 0 ? <EmptyState title="Chưa có thể loại nào" /> : (
          <div className="flex flex-wrap gap-2">
            {genres.map((g) => (
              <Pill key={g.id} href={`/genres/${g.id}`}>
                {g.name}<span className="ml-1.5 text-ink-muted tabular-nums">{g.songCount}</span>
              </Pill>
            ))}
          </div>
        )}
      </QueryView>
    </section>
  );
}
