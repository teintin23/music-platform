// [SHARED] UI kit — tiêu đề section (Quick Picks, Trending…) + link "Xem tất cả" tuỳ chọn.
import Link from "next/link";

export interface SectionHeaderProps {
  title: string;
  href?: string;
  actionLabel?: string;
}

export function SectionHeader({ title, href, actionLabel = "Xem tất cả" }: SectionHeaderProps) {
  return (
    <div className="mb-3 flex items-end justify-between gap-4">
      <h2 className="text-lg font-semibold tracking-[-0.01em] text-ink md:text-xl">{title}</h2>
      {href && (
        <Link href={href} className="text-[13px] font-medium text-ink-muted transition-colors duration-200 hover:text-ink">
          {actionLabel}
        </Link>
      )}
    </div>
  );
}
