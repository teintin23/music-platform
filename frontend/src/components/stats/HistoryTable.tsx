"use client";

// Owner: Tuấn Anh
import type { PlayHistoryItem } from "@/types/playback";
import { usePlayer } from "@/hooks/usePlayer";

function formatDateTime(iso: string): string {
  const d = new Date(iso);
  return d.toLocaleString("vi-VN", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function formatDuration(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${m}:${s.toString().padStart(2, "0")}`;
}

export function HistoryTable({ items }: { items: PlayHistoryItem[] }) {
  const { play } = usePlayer();

  if (items.length === 0) {
    return <p className="text-sm text-zinc-500">Chưa có lượt nghe nào</p>;
  }

  return (
    <div className="overflow-x-auto rounded-lg border border-zinc-800">
      <table className="w-full min-w-[640px] text-sm">
        <thead>
          <tr className="border-b border-zinc-800 text-left text-xs uppercase text-zinc-500">
            <th className="px-3 py-2">Bài hát</th>
            <th className="px-3 py-2">Thời gian</th>
            <th className="px-3 py-2 text-right">Nghe</th>
            <th className="px-3 py-2 text-right">Stream</th>
          </tr>
        </thead>
        <tbody>
          {items.map((item) => (
            <tr
              key={`${item.song.id}-${item.startedTime}`}
              className="border-b border-zinc-900 cursor-pointer hover:bg-zinc-900/60"
              onClick={() => play(item.song)}
            >
              <td className="px-3 py-2">
                <div className="font-medium text-white">{item.song.title}</div>
                <div className="text-xs text-zinc-500">
                  {item.song.artists.map((a) => a.name).join(", ")}
                </div>
              </td>
              <td className="px-3 py-2 text-zinc-400">{formatDateTime(item.startedTime)}</td>
              <td className="px-3 py-2 text-right text-zinc-400">
                {formatDuration(item.secondListened)}
              </td>
              <td className="px-3 py-2 text-right">
                {item.isStream ? (
                  <span className="text-green-400">✓</span>
                ) : (
                  <span className="text-zinc-600">–</span>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
