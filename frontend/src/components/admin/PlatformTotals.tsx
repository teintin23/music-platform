"use client";
// Owner: [Hoàng Anh] — số tổng của nền tảng (US-17-AC1, Rule 26). API + StatCard của Tuấn Anh (README §4).

import { QueryView } from "@/components/catalog/QueryView";
import { StatCard } from "@/components/stats/StatCard";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { statsService } from "@/services/stats.service";

const n = (v: number) => v.toLocaleString("vi-VN");

export function PlatformTotals() {
  const query = useCatalogQuery("admin:overview", () => statsService.adminOverview());
  return (
    <QueryView query={query} loading={<div className="h-[92px] animate-pulse rounded-xl bg-surface" />}>
      {(o) => (
        <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
          <StatCard label="Bài hát" value={n(o.totalSongs)} />
          <StatCard label="Người dùng" value={n(o.totalUsers)} />
          <StatCard label="Nghệ sĩ" value={n(o.totalArtists)} />
          <StatCard label="Stream hôm nay" value={n(o.streamsToday)} />
        </div>
      )}
    </QueryView>
  );
}
