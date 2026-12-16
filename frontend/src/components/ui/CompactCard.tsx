// [SHARED] UI kit — thẻ ngang gọn (Daily Mixes): ảnh 56px bên trái, cao 72px (§5).
import Link from "next/link";
import { Artwork } from "@/components/ui/Artwork";
import { cn } from "@/lib/cn";

export interface CompactCardProps {
  title: string;
  eyebrow?: string;
  imageUrl?: string | null;
  href?: string;
  onClick?: () => void;
  className?: string;
}

export function CompactCard({ title, eyebrow, imageUrl, href, onClick, className }: CompactCardProps) {
  const body = (
    <>
      <Artwork src={imageUrl} alt={title} seed={title} className="h-14 w-14 shrink-0" />
      <div className="min-w-0">
        {eyebrow && <p className="truncate text-[11px] text-ink-muted">{eyebrow}</p>}
        <p className="truncate text-sm font-medium text-ink">{title}</p>
      </div>
    </>
  );
  const cls = cn(
    "flex h-[72px] items-center gap-3 rounded-xl border border-line-soft bg-surface px-2 text-left",
    "transition-colors duration-200 hover:bg-surface-hover active:bg-surface-hover",
    className,
  );
  if (href) return <Link href={href} className={cls}>{body}</Link>;
  return <button type="button" onClick={onClick} className={cn(cls, "w-full")}>{body}</button>;
}
