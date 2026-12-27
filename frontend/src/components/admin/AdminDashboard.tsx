"use client";
// Owner: [Hoàng Anh] — /admin/dashboard (US-17, Rules 20, 26). Số liệu do API stats của Tuấn Anh cung cấp.

import { ArtistFollowerTable } from "@/components/admin/ArtistFollowerTable";
import { PlatformTotals } from "@/components/admin/PlatformTotals";
import { StreamsPerDayChart } from "@/components/admin/StreamsPerDayChart";
import { ChartTabs } from "@/components/charts/ChartTabs";

export function AdminDashboard() {
  return (
    <div className="flex flex-col gap-6">
      <h1 className="text-[28px] font-bold tracking-[-0.02em] text-ink">Bảng điều khiển</h1>
      <PlatformTotals />
      <StreamsPerDayChart />
      <section className="flex flex-col gap-4 rounded-xl border border-line-soft bg-surface p-5">
        <h2 className="text-[15px] font-medium text-ink">Bảng xếp hạng</h2>
        <ChartTabs />
      </section>
      <ArtistFollowerTable />
    </div>
  );
}
