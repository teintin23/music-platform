"use client";
import type { HourBucket } from "@/types/stats";

export function StreamsByHourChart({ buckets }: { buckets: HourBucket[] }) {
  const fullBuckets = Array.from({ length: 24 }, (_, i) => {
    const found = buckets.find((b) => b.hour === i);
    return { hour: i, streams: found ? found.streams : 0 };
  });

  const maxStreams = Math.max(...fullBuckets.map((b) => b.streams), 1);

  return (
    <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
      <h3 className="text-sm font-medium text-zinc-300">Lượt nghe theo giờ</h3>
      <div className="mt-4 flex items-end gap-1 h-40">
        {fullBuckets.map((bucket) => {
          const height = (bucket.streams / maxStreams) * 100;
          return (
            <div
              key={bucket.hour}
              className="flex-1 flex flex-col items-center gap-1 group"
              title={`${bucket.hour}h: ${bucket.streams} streams`}
            >
              <div
                className="w-full bg-blue-500 rounded-t group-hover:bg-blue-400 transition-colors"
                style={{ height: `${Math.max(height, bucket.streams > 0 ? 4 : 0)}%` }}
              />
              <div className="text-[10px] text-zinc-500">
                {bucket.hour % 6 === 0 ? `${bucket.hour}h` : ""}
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
