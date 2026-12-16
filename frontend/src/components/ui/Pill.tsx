// [SHARED] UI kit — filter pill. Đang chọn: nền trắng ngà chữ đen; chưa chọn: nền surface (§4.2).
import Link from "next/link";
import { cn } from "@/lib/cn";

export interface PillProps {
  active?: boolean;
  href?: string;
  onClick?: () => void;
  children: React.ReactNode;
  className?: string;
}

export function pillClass(active?: boolean) {
  return cn(
    "inline-flex h-8 items-center rounded-full px-3.5 text-[13px] font-medium whitespace-nowrap transition-colors duration-200",
    active ? "bg-ink text-canvas" : "bg-surface text-ink-soft hover:bg-surface-hover hover:text-ink active:bg-surface-hover",
  );
}

export function Pill({ active, href, onClick, children, className }: PillProps) {
  if (href) {
    return <Link href={href} aria-current={active ? "page" : undefined} className={cn(pillClass(active), className)}>{children}</Link>;
  }
  return (
    <button type="button" aria-pressed={active} onClick={onClick} className={cn(pillClass(active), className)}>
      {children}
    </button>
  );
}
