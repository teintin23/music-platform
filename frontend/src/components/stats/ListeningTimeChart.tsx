"use client";

// Owner: Tuấn Anh · Biểu đồ cột bằng div + Tailwind, không thư viện
import type { TimeBucket } from "@/types/stats";

export function ListeningTimeChart({ buckets }: { buckets: TimeBucket[] }) {
  if (buckets.length === 0) {
    return (
      <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
        <p className="text-sm text-zinc-500">Chưa có dữ liệu</p>
      </div>
    );
  }

  const maxSeconds = Math.max(...buckets.map((b) => b.seconds), 1);

  function formatDuration(seconds: number): string {
    const hours = Math.floor(seconds / 3600);
    const minutes = Math.floor((seconds % 3600) / 60);
    if (hours > 0) return `${hours}h ${minutes}m`;
    return `${minutes}m`;
  }

  return (
    <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
      <h3 className="text-sm font-medium text-zinc-300">Thời gian nghe</h3>
      <div className="mt-4 flex items-end gap-1 h-40">
        {buckets.map((bucket) => {
          const height = (bucket.seconds / maxSeconds) * 100;
          return (
            <div
              key={bucket.bucket}
              className="flex-1 flex flex-col items-center gap-1"
              title={`${bucket.bucket}: ${formatDuration(bucket.seconds)}`}
            >
              <div
                className="w-full bg-green-500 rounded-t hover:bg-green-400 transition-colors"
                style={{ height: `${height}%`, minHeight: bucket.seconds > 0 ? "4px" : "0" }}
              />
              <div className="text-[10px] text-zinc-500 truncate w-full text-center">
                {bucket.bucket.slice(-5)}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
