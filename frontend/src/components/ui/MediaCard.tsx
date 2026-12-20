// [SHARED] UI kit — thẻ lưới (Quick Picks): ảnh 1:1 + tiêu đề + phụ đề, hover sáng nền (§5).
import Link from "next/link";
import { Artwork } from "@/components/ui/Artwork";
import { cn } from "@/lib/cn";

export interface MediaCardProps {
  title: string;
  subtitle?: string;
  imageUrl?: string | null;
  href?: string;
  onClick?: () => void;
  /** circle cho nghệ sĩ */
  shape?: "rounded" | "circle";
  /** Nút nổi trên ảnh khi hover (vd nút Play của player) */
  overlay?: React.ReactNode;
  className?: string;
}

export function MediaCard({ title, subtitle, imageUrl, href, onClick, shape, overlay, className }: MediaCardProps) {
  const body = (
    <>
      <div className="relative">
        <Artwork src={imageUrl} alt={title} seed={title} shape={shape} className="w-full" />
        {overlay && (
          <div className="absolute right-2 bottom-2 translate-y-1 opacity-0 transition-all duration-200 group-hover:translate-y-0 group-hover:opacity-100">
            {overlay}
          </div>
        )}
      </div>
      <div className={cn("mt-3 min-w-0", shape === "circle" && "text-center")}>
        <p className="truncate text-sm font-medium text-ink">{title}</p>
        {subtitle && <p className="mt-0.5 truncate text-xs text-ink-soft">{subtitle}</p>}
      </div>
    </>
  );
  const cls = cn(
    "group block rounded-xl border border-line-soft bg-surface p-3 text-left transition-colors duration-200",
    "hover:bg-surface-hover active:bg-surface-hover",
    className,
  );
  if (href) return <Link href={href} className={cls}>{body}</Link>;
  return <button type="button" onClick={onClick} className={cn(cls, "w-full")}>{body}</button>;
}
