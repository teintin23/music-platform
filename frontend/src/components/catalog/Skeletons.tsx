// Owner: [Linh] — khung chờ khi đang tải.
const range = (n: number) => Array.from({ length: n }, (_, i) => i);

export function SongListSkeleton({ rows = 8 }: { rows?: number }) {
  return (
    <div className="flex animate-pulse flex-col gap-1 rounded-xl border border-line-soft bg-surface/40 p-1.5">
      {range(rows).map((i) => (
        <div key={i} className="flex items-center gap-3 px-2 py-1.5">
          <div className="ml-11 h-9 w-9 shrink-0 rounded-lg bg-surface-hover" />
          <div className="h-3.5 w-40 rounded bg-surface-hover" />
        </div>
      ))}
    </div>
  );
}

export function CardGridSkeleton({ cards = 6 }: { cards?: number }) {
  return (
    <div className="grid animate-pulse grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
      {range(cards).map((i) => (
        <div key={i} className="rounded-xl border border-line-soft bg-surface p-3">
          <div className="aspect-square rounded-lg bg-surface-hover" />
          <div className="mt-3 h-3.5 w-2/3 rounded bg-surface-hover" />
        </div>
      ))}
    </div>
  );
}

export function DetailSkeleton() {
  return (
    <div className="flex flex-col gap-8">
      <div className="flex animate-pulse items-center gap-6">
        <div className="h-32 w-32 shrink-0 rounded-xl bg-surface md:h-40 md:w-40" />
        <div className="flex flex-col gap-3">
          <div className="h-7 w-48 rounded bg-surface" />
          <div className="h-4 w-28 rounded bg-surface" />
        </div>
      </div>
      <SongListSkeleton />
    </div>
  );
}
