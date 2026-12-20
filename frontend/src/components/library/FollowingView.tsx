"use client";
// Owner: [Hoàng Anh] — trang /library/following: nghệ sĩ đang theo dõi, mới nhất trước, kèm thời điểm (US-09-AC5).

import { UserRoundPlus } from "lucide-react";
import { CardGridSkeleton } from "@/components/catalog/Skeletons";
import { QueryView } from "@/components/catalog/QueryView";
import { EmptyState } from "@/components/ui/EmptyState";
import { MediaCard } from "@/components/ui/MediaCard";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { libraryService } from "@/services/library.service";

const date = (iso: string) => new Date(iso).toLocaleDateString("vi-VN");

export function FollowingView() {
  const query = useCatalogQuery("library:following", libraryService.following);
  return (
    <div className="flex flex-col gap-8">
      <h1 className="text-2xl font-semibold tracking-tight text-ink">Đang theo dõi</h1>
      <QueryView query={query} loading={<CardGridSkeleton />}>
        {(list) => list.length === 0 ? (
          <EmptyState icon={UserRoundPlus} title="Chưa theo dõi nghệ sĩ nào"
                      description="Mở trang một nghệ sĩ và bấm “Theo dõi”." />
        ) : (
          <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
            {list.map((f) => (
              <MediaCard key={f.artist.id} href={`/artists/${f.artist.id}`} title={f.artist.name}
                         subtitle={`Theo dõi từ ${date(f.followedTime)}`} imageUrl={f.artist.avatarUrl} shape="circle" />
            ))}
          </div>
        )}
      </QueryView>
    </div>
  );
}
