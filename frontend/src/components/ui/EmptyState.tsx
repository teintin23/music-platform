// [SHARED] UI kit — dùng cho trạng thái "không có dữ liệu" và lỗi.
import { cn } from "@/lib/cn";

export interface EmptyStateProps {
  title: string;
  description?: string;
  action?: React.ReactNode;
  tone?: "neutral" | "error";
  className?: string;
}

export function EmptyState({ title, description, action, tone = "neutral", className }: EmptyStateProps) {
  return (
    <div className={cn("flex flex-col items-center gap-2 rounded-xl border border-dashed border-zinc-800 px-6 py-10 text-center", className)}>
      <p className={cn("font-medium", tone === "error" ? "text-red-400" : "text-zinc-200")}>{title}</p>
      {description && <p className="max-w-md text-sm text-zinc-500">{description}</p>}
      {action && <div className="mt-2">{action}</div>}
    </div>
  );
}
