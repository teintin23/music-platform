"use client";
import type { ArtistSongStat } from "@/types/stats";

function formatNumber(n: number): string {
  if (n >= 1000000) return (n / 1000000).toFixed(1) + "M";
  if (n >= 1000) return (n / 1000).toFixed(1) + "K";
  return n.toString();
}

export function SongStatsTable({ songs }: { songs: ArtistSongStat[] }) {
  if (songs.length === 0) {
    return (
      <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
        <p className="text-sm text-zinc-500">Chưa có dữ liệu bài hát</p>
      </div>
    );
  }

  return (
    <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
      <h3 className="text-sm font-medium text-zinc-300 mb-3">Top bài hát</h3>
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-zinc-800 text-left text-xs uppercase text-zinc-500">
              <th className="px-3 py-2">#</th>
              <th className="px-3 py-2">Bài hát</th>
              <th className="px-3 py-2 text-right">Lượt nghe</th>
              <th className="px-3 py-2 text-right">Kỳ trước</th>
            </tr>
          </thead>
          <tbody>
            {songs.map((item, i) => (
              <tr key={item.song.id} className="border-b border-zinc-900 last:border-0">
                <td className="px-3 py-2 text-zinc-400">{i + 1}</td>
                <td className="px-3 py-2">
                  <div className="font-medium text-white">{item.song.title}</div>
                </td>
                <td className="px-3 py-2 text-right text-zinc-300">
                  {formatNumber(item.streams)}
                </td>
                <td className="px-3 py-2 text-right text-zinc-500">
                  {item.previousStreams > 0 ? formatNumber(item.previousStreams) : "–"}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
