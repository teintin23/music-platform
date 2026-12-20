"use client";
// Owner: [Hoàng Anh] — 4 số tổng của nền tảng (US-17-AC1, Rule 26). StatCard của Tuấn Anh (README §4).

import { QueryView } from "@/components/catalog/QueryView";
import { StatCard } from "@/components/stats/StatCard";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { adminService } from "@/services/admin.service";

const n = (v: number) => v.toLocaleString("vi-VN");

export function PlatformTotals() {
  const query = useCatalogQuery("admin:overview", adminService.overview);
  return (
    <QueryView query={query} loading={<div className="h-[92px] animate-pulse rounded-xl bg-surface" />}>
      {(o) => (
        <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
          <StatCard label="Bài hát" value={n(o.totalSongs)} hint="đang hiển thị" />
          <StatCard label="Người dùng" value={n(o.totalUsers)} />
          <StatCard label="Nghệ sĩ" value={n(o.totalArtists)} />
          <StatCard label="Stream hôm nay" value={n(o.streamsToday)} hint="lượt nghe ≥ 15 giây" />
        </div>
      )}
    </QueryView>
  );
}
