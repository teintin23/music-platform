"use client";
// Owner: [Linh] — US-10-AC3: bài theo genre, có phân trang.
import { useState } from "react";
import { EmptyState } from "@/components/ui/EmptyState";
import { Pagination } from "@/components/catalog/Pagination";
import { QueryView } from "@/components/catalog/QueryView";
import { SongListSkeleton } from "@/components/catalog/Skeletons";
import { TrackList } from "@/components/catalog/TrackList";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

export function GenreView({ genreId }: { genreId: string }) {
  const id = Number(genreId);
  const [page, setPage] = useState(0);
  const genres = useCatalogQuery("genres", catalogService.genres);
  const query = useCatalogQuery(`genre-${genreId}-${page}`, () => catalogService.genreSongs(id, page));
  const name = genres.data?.find((g) => g.id === id)?.name;
  return (
    <div className="flex flex-col gap-6">
      <header>
        <p className="text-[11px] font-semibold tracking-[0.08em] text-ink-muted uppercase">Thể loại</p>
        <h1 className="mt-1 min-h-10 text-[28px] leading-tight font-bold tracking-[-0.02em] text-ink md:text-[32px]">{name}</h1>
      </header>
      <QueryView query={query} loading={<SongListSkeleton />}>
        {(data) => data.items.length === 0 ? <EmptyState title="Chưa có bài hát nào thuộc thể loại này" /> : (
          <div>
            <TrackList songs={data.items} startIndex={data.page * data.size} />
            <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />
          </div>
        )}
      </QueryView>
    </div>
  );
}
