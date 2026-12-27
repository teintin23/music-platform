"use client";
// Owner: Tuan Anh

interface Props {
  current: number;
  total: number;
  onSeek: (seconds: number) => void;
}

function formatTime(s: number): string {
  if (!isFinite(s) || s < 0) s = 0;
  const m = Math.floor(s / 60);
  const sec = Math.floor(s % 60);
  return `${m}:${sec.toString().padStart(2, "0")}`;
}

export function ProgressBar({ current, total, onSeek }: Props) {
  const percent = total > 0 ? (current / total) * 100 : 0;

  const handleClick = (e: React.MouseEvent<HTMLDivElement>) => {
    if (total <= 0) return;
    const rect = e.currentTarget.getBoundingClientRect();
    const ratio = (e.clientX - rect.left) / rect.width;
    onSeek(Math.max(0, Math.min(1, ratio)) * total);
  };

  return (
    <div className="flex items-center gap-2 w-full max-w-md">
      <span className="text-xs text-zinc-400 w-10 text-right tabular-nums">
        {formatTime(current)}
      </span>
      <div
        className="flex-1 h-1 bg-zinc-700 rounded-full cursor-pointer group"
        onClick={handleClick}
        role="slider"
        aria-valuemin={0}
        aria-valuemax={total}
        aria-valuenow={current}
        aria-label="Seek"
      >
        <div
          className="h-full bg-white rounded-full group-hover:bg-green-500 transition-colors"
          style={{ width: `${percent}%` }}
        />
      </div>
      <span className="text-xs text-zinc-400 w-10 tabular-nums">{formatTime(total)}</span>
    </div>
  );
}