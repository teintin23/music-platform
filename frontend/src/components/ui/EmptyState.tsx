// [SHARED] UI kit — trạng thái "không có dữ liệu" và lỗi.
import { CircleAlert, Inbox, type LucideIcon } from "lucide-react";
import { cn } from "@/lib/cn";

export interface EmptyStateProps {
  title: string;
  description?: string;
  action?: React.ReactNode;
  tone?: "neutral" | "error";
  icon?: LucideIcon;
  className?: string;
}

export function EmptyState({ title, description, action, tone = "neutral", icon, className }: EmptyStateProps) {
  const Icon = icon ?? (tone === "error" ? CircleAlert : Inbox);
  return (
    <div className={cn("flex flex-col items-center gap-2 rounded-xl border border-line-soft bg-surface/50 px-6 py-12 text-center", className)}>
      <span className={cn("mb-1 flex h-11 w-11 items-center justify-center rounded-full",
                          tone === "error" ? "bg-red-500/10 text-danger" : "bg-surface-hover text-ink-soft")}>
        <Icon aria-hidden strokeWidth={1.75} className="h-5 w-5" />
      </span>
      <p className={cn("text-[15px] font-medium", tone === "error" ? "text-danger" : "text-ink")}>{title}</p>
      {description && <p className="max-w-md text-[13px] text-ink-soft">{description}</p>}
      {action && <div className="mt-3">{action}</div>}
    </div>
  );
}
