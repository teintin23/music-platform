// [SHARED] UI kit.
import { cn } from "@/lib/cn";

export function Spinner({ className, label = "Đang tải…" }: { className?: string; label?: string }) {
  return (
    <span role="status" className={cn("inline-flex items-center gap-2 text-sm text-zinc-400", className)}>
      <span className="h-4 w-4 animate-spin rounded-full border-2 border-zinc-500 border-t-transparent" />
      {label}
    </span>
  );
}
