"use client";

// Owner: Tuấn Anh · Trang thống kê listener (spec 2.8, 4.7)
import { useEffect, useState } from "react";
import { statsService } from "@/services/stats.service";
import type { ListenerSummary, TimeBucket } from "@/types/stats";
import type { PlayHistoryItem } from "@/types/playback";
import { StatCard } from "@/components/stats/StatCard";
import { TopList } from "@/components/stats/TopList";
import { ListeningTimeChart } from "@/components/stats/ListeningTimeChart";
import { HistoryTable } from "@/components/stats/HistoryTable";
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
  | { status: "success"; summary: ListenerSummary; buckets: TimeBucket[]; history: PlayHistoryItem[] }
  | { status: "error"; message: string };

export default function StatsPage() {
  const [period, setPeriod] = useState<Period>("all_time");
  
  const [state, setState] = useState<FetchState>({ status: "loading" });
  const [lastFetched, setLastFetched] = useState<Period>("all_time");

  // Reset state synchronously during render when dependencies change.
  // This avoids the "setState in effect" lint error and prevents cascading renders.
  if (lastFetched !== period) {
    setLastFetched(period);
    setState({ status: "loading" });
  }

  useEffect(() => {
    const token = getToken();
    if (!token) {
      // Tạm thời bỏ qua redirect để test UI, hoặc giữ lại nếu đã có trang login
      // window.location.assign(`/login?next=${encodeURIComponent(window.location.pathname)}`);
      // return;
    }

    Promise.all([
      statsService.summary(period),
      statsService.listeningTime("day"),
      statsService.history(undefined, undefined, 0, 20),
    ])
      .then(([summary, buckets, historyPage]) => {
        setState({ 
          status: "success", 
          summary, 
          buckets, 
          history: historyPage.items 
        });
      })
      .catch((err) => {
        setState({ 
          status: "error", 
          message: err instanceof Error ? err.message : "Không thể tải thống kê" 
        });
      });
  }, [period]);

  function formatDuration(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    if (hours > 0) return `${hours}h ${minutes}m`;
    return `${minutes}m`;
  }

  if (state.status === "loading") {
    return <p className="text-sm text-zinc-400">Đang tải thống kê…</p>;
  }

  if (state.status === "error") {
    return <p className="text-sm text-red-400">{state.message}</p>;
  }

  if (state.status !== "success") {
    return null;
  }

  const { summary, buckets, history } = state;

  return (
    <section className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold">Thống kê của bạn</h1>
        <p className="mt-1 text-sm text-zinc-400">
          Xem lịch sử nghe và top bài hát, nghệ sĩ, thể loại yêu thích.
        </p>
      </div>

      {/* Period selector */}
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

      {/* Summary cards */}
      <div className="grid grid-cols-2 gap-4 md:grid-cols-4">
        <StatCard label="Streams" value={summary.totalStreams} />
        <StatCard label="Thời gian nghe" value={formatDuration(summary.totalListeningSec)} />
        <StatCard
          label="Rank trên chart"
          value={summary.listenerChartRank ?? "–"}
          hint={summary.listenerChartRank ? "Listener chart" : "Chưa có trên chart"}
        />
        <StatCard label="Kỳ" value={periods.find((p) => p.value === period)?.label ?? ""} />
      </div>

      {/* Top lists */}
      <div className="grid gap-4 md:grid-cols-3">
        <TopList
          title="Top bài hát"
          items={summary.topSongs.map((s) => ({
            name: s.song.title,
            subtitle: s.song.artists.map((a) => a.name).join(", "),
            value: s.streams,
          }))}
        />
        <TopList
          title="Top nghệ sĩ"
          items={summary.topArtists.map((a) => ({
            name: a.artist.name,
            value: a.streams,
          }))}
        />
        <TopList
          title="Top thể loại"
          items={summary.topGenres.map((g) => ({
            name: g.genre.name,
            value: g.streams,
          }))}
        />
      </div>

      {/* Listening time chart */}
      <ListeningTimeChart buckets={buckets} />

      {/* History */}
      <div>
        <h2 className="text-lg font-semibold mb-3">Lịch sử nghe</h2>
        <HistoryTable items={history} />
      </div>
    </section>
  );
}