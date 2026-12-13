"use client";
// [SHARED] Sidebar (desktop) + thanh điều hướng ngang (mobile). Link khai báo ở navItems.ts.
import Link from "next/link";
import { usePathname } from "next/navigation";
import { useAuth } from "@/hooks/useAuth";
import { cn } from "@/lib/cn";
import { LIBRARY_NAV, MAIN_NAV, WORKSPACE_NAV, isActive, type NavItem } from "@/components/layout/navItems";

function NavLink({ item, pathname }: { item: NavItem; pathname: string }) {
  const active = isActive(pathname, item.href);
  return (
    <Link
      href={item.href}
      aria-current={active ? "page" : undefined}
      className={cn(
        "flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors",
        active ? "bg-zinc-800 text-white" : "text-zinc-400 hover:bg-zinc-900 hover:text-white",
      )}
    >
      <span aria-hidden className="w-4 text-center">{item.icon}</span>
      {item.label}
    </Link>
  );
}

export function Sidebar() {
  const pathname = usePathname();
  const { user } = useAuth();
  const section = (title: string, items: NavItem[]) => {
    const shown = items.filter((i) => !i.visible || i.visible(user));
    if (shown.length === 0) return null;
    return (
      <nav aria-label={title} className="flex flex-col gap-1">
        <p className="px-3 pb-1 text-xs font-semibold uppercase tracking-wider text-zinc-500">{title}</p>
        {shown.map((i) => <NavLink key={i.href} item={i} pathname={pathname} />)}
      </nav>
    );
  };

  return (
    <aside className="hidden w-60 shrink-0 flex-col gap-6 border-r border-zinc-900 bg-black px-3 py-5 md:flex">
      <Link href="/" className="px-3 text-lg font-bold tracking-tight">
        Music<span className="text-emerald-500">Platform</span>
      </Link>
      {section("Khám phá", MAIN_NAV)}
      {section("Thư viện", LIBRARY_NAV)}
      {section("Không gian làm việc", WORKSPACE_NAV)}
    </aside>
  );
}

export function MobileNav() {
  const pathname = usePathname();
  const { user } = useAuth();
  const items = [...MAIN_NAV, ...LIBRARY_NAV, ...WORKSPACE_NAV].filter((i) => !i.visible || i.visible(user));
  return (
    <nav aria-label="Điều hướng" className="flex gap-1 overflow-x-auto border-b border-zinc-900 px-3 py-2 [scrollbar-width:none] md:hidden [&::-webkit-scrollbar]:hidden">
      {items.map((i) => (
        <Link
          key={i.href}
          href={i.href}
          className={cn(
            "whitespace-nowrap rounded-full px-3 py-1 text-xs font-medium",
            isActive(pathname, i.href) ? "bg-zinc-100 text-black" : "bg-zinc-900 text-zinc-300",
          )}
        >
          {i.label}
        </Link>
      ))}
    </nav>
  );
}
