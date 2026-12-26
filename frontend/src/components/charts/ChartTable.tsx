"use client";

// Owner: Tuan Anh · Contract: docs/api/README.md §4
import type { ChartResponse } from "@/types/chart";
import { MovementBadge } from "@/components/charts/MovementBadge";
import { usePlayer } from "@/hooks/usePlayer";

function formatDateTime(value: string): string {
  const date = new Date(value);

  return date.toLocaleString("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
}

function formatSeconds(totalSeconds: number): string {
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;

  if (minutes === 0) {
    return `${seconds}s`;
  }

  return `${minutes}m ${seconds}s`;
}

export function ChartTable({ chart }: { chart: ChartResponse }) {
  const { play } = usePlayer();

  const isSongChart = chart.type === "song";
  const songQueue = chart.entries.flatMap((entry) =>
    entry.song ? [entry.song] : []
  );

  return (
    <div className="space-y-3">
      <p className="text-sm text-zinc-400">
        Cập nhật lúc {formatDateTime(chart.generatedTime)}
      </p>

      <div className="overflow-x-auto rounded-lg border border-zinc-800">
        <table className="w-full min-w-[640px] text-sm">
          <thead>
            <tr className="border-b border-zinc-800 text-left text-xs uppercase text-zinc-500">
              <th className="w-12 px-3 py-2">Rank</th>
              <th className="w-20 px-3 py-2">Move</th>
              <th className="px-3 py-2">Item</th>
              <th className="px-3 py-2 text-right">Streams</th>
              <th className="px-3 py-2 text-right">Listeners</th>
              <th className="px-3 py-2 text-right">Listening time</th>
            </tr>
          </thead>

          <tbody>
            {chart.entries.length === 0 && (
              <tr>
                <td colSpan={6} className="px-3 py-6 text-center text-zinc-500">
                  Chưa có dữ liệu cho chart này
                </td>
              </tr>
            )}

            {chart.entries.map((entry) => {
              const title = entry.song
                ? entry.song.title
                : entry.artist
                  ? entry.artist.name
                  : entry.user?.username ?? "Unknown";

              const subtitle = entry.song
                ? entry.song.artists.map((artist) => artist.name).join(", ")
                : entry.artist
                  ? "Artist"
                  : "Listener";

              return (
                <tr
                  key={`${chart.type}-${entry.rank}`}
                  className={
                    isSongChart && entry.song
                      ? "cursor-pointer border-b border-zinc-900 transition-colors hover:bg-zinc-900/60"
                      : "border-b border-zinc-900"
                  }
                  onClick={() => {
                    if (entry.song) {
                      play(entry.song, songQueue);
                    }
                  }}
                >
                  <td className="px-3 py-2 font-semibold">{entry.rank}</td>
                  <td className="px-3 py-2">
                    <MovementBadge movement={entry.movement} />
                  </td>
                  <td className="px-3 py-2">
                    <div className="font-medium">{title}</div>
                    <div className="text-xs text-zinc-500">{subtitle}</div>
                  </td>
                  <td className="px-3 py-2 text-right">{entry.totalStream}</td>
                  <td className="px-3 py-2 text-right">
                    {entry.distinctListener ?? "-"}
                  </td>
                  <td className="px-3 py-2 text-right">
                    {formatSeconds(entry.totalListeningTime)}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
