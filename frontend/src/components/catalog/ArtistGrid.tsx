"use client";
// Owner: [Linh] — danh sách nghệ sĩ theo tên, có phân trang (US-10-AC5).
import { useState } from "react";
import { EmptyState } from "@/components/ui/EmptyState";
import { ArtistCard } from "@/components/catalog/ArtistCard";
import { CardGrid } from "@/components/catalog/CardGrid";
import { Pagination } from "@/components/catalog/Pagination";
import { QueryView } from "@/components/catalog/QueryView";
import { CardGridSkeleton } from "@/components/catalog/Skeletons";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

export interface ArtistGridProps {
  size?: number;
  /** false: chỉ hiện trang đầu (trang chủ) */
  paged?: boolean;
}

export function ArtistGrid({ size = 24, paged = true }: ArtistGridProps) {
  const [page, setPage] = useState(0);
  const query = useCatalogQuery(`artists-${page}-${size}`, () => catalogService.artists(page, size));
  return (
    <QueryView query={query} loading={<CardGridSkeleton cards={size} />}>
      {(data) => data.items.length === 0 ? <EmptyState title="Chưa có nghệ sĩ nào" /> : (
        <>
          <CardGrid>{data.items.map((a) => <ArtistCard key={a.id} artist={a} />)}</CardGrid>
          {paged && <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />}
        </>
      )}
    </QueryView>
  );
}
