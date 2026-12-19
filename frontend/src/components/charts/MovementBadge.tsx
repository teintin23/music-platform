// Owner: Tuan Anh · Rule 24
import type { Movement } from "@/types/chart";

const movementConfig: Record<
  Movement,
  {
    label: string;
    className: string;
  }
> = {
  up: {
    label: "▲",
    className: "text-green-400",
  },
  down: {
    label: "▼",
    className: "text-red-400",
  },
  same: {
    label: "–",
    className: "text-zinc-400",
  },
  new: {
    label: "NEW",
    className: "text-sky-400",
  },
};

export function MovementBadge({ movement }: { movement: Movement }) {
  const config = movementConfig[movement];

  return (
    <span
      className={`inline-flex min-w-10 justify-center rounded px-1.5 py-0.5 text-xs font-semibold ${config.className}`}
      aria-label={`Movement: ${movement}`}
    >
      {config.label}
    </span>
  );
}
