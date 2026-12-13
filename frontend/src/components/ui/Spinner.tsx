// [SHARED] UI kit.
import { LoaderCircle } from "lucide-react";
import { cn } from "@/lib/cn";

export function Spinner({ className, label = "Đang tải…" }: { className?: string; label?: string }) {
  return (
    <span role="status" className={cn("inline-flex items-center gap-2 text-sm text-ink-soft", className)}>
      <LoaderCircle aria-hidden strokeWidth={1.75} className="h-4 w-4 animate-spin text-accent" />
      {label}
    </span>
  );
}
