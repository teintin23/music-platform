"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { statsService } from "@/services/stats.service";
import type { ArtistOverview, ArtistSongStat, HourBucket, FollowerItem } from "@/types/stats";
import type { Page } from "@/types/common";
import { ArtistOverviewCards } from "@/components/stats/ArtistOverviewCards";
import { SongStatsTable } from "@/components/stats/SongStatsTable";
import { StreamsByHourChart } from "@/components/stats/StreamsByHourChart";
import { FollowerList } from "@/components/stats/FollowerList";
import { getToken } from "@/services/http";

type Period = "last_7_days" | "last_30_days" | "current_month" | "all_time";

const periods: { value: Period; label: string }[] = [
  { value: "last_7_days", label: "7 ngày" },
  { value: "last_30_days", label: "30 ngày" },
  { value: "current_month", label: "Tháng này" },
  { value: "all_time", label: "Tất cả" },
];

type FetchState =
  | { status: "loading" }
  | { status: "success"; overview: ArtistOverview; songs: ArtistSongStat[]; hourlyStreams: HourBucket[]; followers: Page<FollowerItem> }
  | { status: "error"; message: string };

export default function AnalyticsPage() {
  const router = useRouter();
  const [period, setPeriod] = useState<Period>("last_7_days");
  
  const [state, setState] = useState<FetchState>({ status: "loading" });
  const [lastFetched, setLastFetched] = useState<Period>("last_7_days");

  // Reset state synchronously during render when dependencies change.
  // This avoids the "setState in effect" lint error and prevents cascading renders.
  if (lastFetched !== period) {
    setLastFetched(period);
    setState({ status: "loading" });
  }

  useEffect(() => {
    const token = getToken();
    if (!token) {
      // Use Next.js router for internal navigation instead of window.location.assign
      router.push(`/login?next=${encodeURIComponent(window.location.pathname)}`);
      return;
    }

    Promise.all([
      statsService.artistOverview(period),
      statsService.artistSongs(period),
      statsService.artistStreamsByHour(period),
      statsService.artistFollowers(0, 10),
    ])
      .then(([overview, songs, hourlyStreams, followers]) => {
        setState({ 
          status: "success", 
          overview, 
          songs, 
          hourlyStreams, 
          followers 
        });
      })
      .catch((err) => {
        setState({ 
          status: "error", 
          message: err instanceof Error ? err.message : "Không thể tải phân tích" 
        });
      });
  }, [period, router]);

  if (state.status === "loading") {
    return <p className="text-sm text-zinc-400">Đang tải phân tích…</p>;
  }

  if (state.status === "error") {
    return <p className="text-sm text-red-400">{state.message}</p>;
  }

  if (state.status !== "success") {
    return null;
  }

  const { overview, songs, hourlyStreams, followers } = state;

  return (
    <section className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold">Phân tích nghệ sĩ</h1>
        <p className="mt-1 text-sm text-zinc-400">
          Theo dõi lượt nghe, người nghe hàng tháng và người theo dõi.
        </p>
      </div>

      <div className="flex flex-wrap gap-2">
        {periods.map((p) => (
          <button
            key={p.value}
            onClick={() => setPeriod(p.value)}
            className={
              period === p.value
                ? "rounded-full bg-white px-4 py-1.5 text-sm font-medium text-black"
                : "rounded-full border border-zinc-700 px-4 py-1.5 text-sm text-zinc-300 hover:border-zinc-500"
            }
          >
            {p.label}
          </button>
        ))}
      </div>

      <ArtistOverviewCards overview={overview} />
      
      <div className="grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2">
          <SongStatsTable songs={songs} />
        </div>
        <div>
          <StreamsByHourChart buckets={hourlyStreams} />
        </div>
      </div>

      <FollowerList followers={followers} />
    </section>
  );
}
