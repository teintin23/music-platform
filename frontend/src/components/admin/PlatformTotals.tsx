"use client";
// Owner: [Hoàng Anh] — số tổng của nền tảng (US-17-AC1, Rule 26). StatCard của Tuấn Anh (README §4).
// overview của stats chưa có tổng nghệ sĩ → lấy totalItems của GET /api/catalog/artists (Linh, public).

import { QueryView } from "@/components/catalog/QueryView";
import { lastDays } from "@/components/admin/dateRange";
import { StatCard } from "@/components/stats/StatCard";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { adminService } from "@/services/admin.service";
import { catalogService } from "@/services/catalog.service";

const n = (v: number) => v.toLocaleString("vi-VN");

async function loadTotals() {
  const { from, to } = lastDays(1);
  const [overview, artists] = await Promise.all([adminService.overview(from, to), catalogService.artists(0, 1)]);
  return { ...overview, totalArtists: artists.totalItems };
}

export function PlatformTotals() {
  const query = useCatalogQuery("admin:overview", loadTotals);
  return (
    <QueryView query={query} loading={<div className="h-[92px] animate-pulse rounded-xl bg-surface" />}>
      {(o) => (
        <div className="grid grid-cols-2 gap-4 lg:grid-cols-4">
          <StatCard label="Bài hát" value={n(o.totalSongs)} />
          <StatCard label="Người dùng" value={n(o.totalUsers)} />
          <StatCard label="Nghệ sĩ" value={n(o.totalArtists)} />
          <StatCard label="Stream hôm nay" value={n(o.totalStreams)}
                    hint={`${n(o.dailyActiveUsers)} người nghe · ${n(o.totalPlays)} lượt phát`} />
        </div>
      )}
    </QueryView>
  );
}
