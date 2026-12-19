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

export default function StatsPage() {
  const [period, setPeriod] = useState<Period>("all_time"); // Mặc định "all_time" để thấy dữ liệu seed
  const [summary, setSummary] = useState<ListenerSummary | null>(null);
  const [buckets, setBuckets] = useState<TimeBucket[]>([]);
  const [history, setHistory] = useState<PlayHistoryItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const token = getToken();
    if (!token) {
      // Nếu chưa có token, tạm thời bỏ qua redirect để bạn có thể thấy UI (hoặc dùng token giả như đã hướng dẫn)
      // window.location.assign(`/login?next=${encodeURIComponent(window.location.pathname)}`);
      // return;
    }

    setLoading(true);
    setError(null);

    Promise.all([
      statsService.summary(period),
      statsService.listeningTime("day"),
      statsService.history(undefined, undefined, 0, 20),
    ])
      .then(([s, b, h]) => {
        setSummary(s);
        setBuckets(b);
        setHistory(h.items);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "Không thể tải thống kê"))
      .finally(() => setLoading(false));
  }, [period]);

  if (loading) {
    return <p className="text-sm text-zinc-400">Đang tải thống kê…</p>;
  }

  if (error) {
    return <p className="text-sm text-red-400">{error}</p>;
  }

  if (!summary) {
    return null;
  }

  function formatDuration(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    if (hours > 0) return `${hours}h ${minutes}m`;
    return `${minutes}m`;
  }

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
