"use client";
import type { ArtistOverview } from "@/types/stats";
import { StatCard } from "@/components/stats/StatCard";

export function ArtistOverviewCards({ overview }: { overview: ArtistOverview }) {
  return (
    <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
      <StatCard label="Lượt nghe" value={overview.totalStreams.toLocaleString()} />
      <StatCard label="Người nghe / tháng" value={overview.monthlyListeners.toLocaleString()} />
      <StatCard label="Người theo dõi" value={overview.followerCount.toLocaleString()} />
      <StatCard 
        label="Theo dõi mới (7 ngày)" 
        value={`+${overview.newFollowers7d}`} 
        hint={`+${overview.newFollowers30d} trong 30 ngày`}
      />
    </div>
  );
}
