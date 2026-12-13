"use client";
// [SHARED] Sidebar 240px: logo, nhóm menu (cuộn được), user + thẻ CTA ghim ở đáy (design-system §4.1).
// Dùng chung cho desktop (cố định) và drawer trên mobile. Link khai báo ở navItems.ts.
import Link from "next/link";
import { usePathname } from "next/navigation";
import { LayoutDashboard, LogIn, MicVocal, Sparkles, type LucideIcon } from "lucide-react";
import { Avatar } from "@/components/ui/Avatar";
import { Brand } from "@/components/layout/Brand";
import { NAV_SECTIONS, isActive, type NavItem } from "@/components/layout/navItems";
import { useAuth } from "@/hooks/useAuth";
import { cn } from "@/lib/cn";
import type { MeResponse } from "@/types/user";

function NavLink({ item, pathname }: { item: NavItem; pathname: string }) {
  const active = isActive(pathname, item.href);
  const Icon = item.icon;
  return (
    <Link
      href={item.href}
      aria-current={active ? "page" : undefined}
      className={cn(
        "flex h-9 items-center gap-3 rounded-lg px-3 text-sm font-medium transition-colors duration-200",
        active ? "bg-surface-hover text-ink" : "text-ink-soft hover:bg-surface hover:text-ink active:bg-surface-hover",
      )}
    >
      <Icon aria-hidden strokeWidth={1.75} className={cn("h-[18px] w-[18px] shrink-0", active ? "text-ink" : "text-ink-muted")} />
      <span className="truncate">{item.label}</span>
    </Link>
  );
}

/** Thẻ CTA ở đáy sidebar — thay cho "Go Premium" của mockup, theo vai trò người dùng. */
function ctaFor(user: MeResponse | null): { href: string; label: string; icon: LucideIcon } {
  if (!user) return { href: "/login", label: "Đăng nhập để lưu nhạc", icon: LogIn };
  if (user.role === "admin") return { href: "/admin/dashboard", label: "Bảng điều khiển", icon: LayoutDashboard };
  if (user.artistId == null) return { href: "/studio", label: "Trở thành artist", icon: Sparkles };
  return { href: "/studio", label: "Mở Studio", icon: MicVocal };
}

function SidebarFooter({ user }: { user: MeResponse | null }) {
  const cta = ctaFor(user);
  const Icon = cta.icon;
  return (
    <div className="flex flex-col gap-2 border-t border-line p-3">
      {user && (
        <Link href="/account"
              className="flex items-center gap-3 rounded-lg bg-surface px-3 py-2 transition-colors duration-200 hover:bg-surface-hover">
          <Avatar name={user.username} size="sm" />
          <span className="min-w-0">
            <span className="block truncate text-sm font-medium text-ink">{user.username}</span>
            <span className="block truncate text-[11px] text-ink-muted">
              {user.role === "admin" ? "Quản trị viên" : user.artistId != null ? "Artist" : "Listener"}
            </span>
          </span>
        </Link>
      )}
      <Link
        href={cta.href}
        className="flex items-center gap-2 rounded-lg border border-accent/30 bg-accent/10 px-3 py-2 text-sm font-medium text-indigo-200 transition-colors duration-200 hover:border-accent/50 hover:bg-accent/15"
      >
        <Icon aria-hidden strokeWidth={1.75} className="h-4 w-4 shrink-0" />
        <span className="truncate">{cta.label}</span>
      </Link>
    </div>
  );
}

export function SidebarContent() {
  const pathname = usePathname();
  const { user, loading } = useAuth();
  return (
    <div className="flex h-full min-h-0 flex-col">
      <div className="flex h-16 shrink-0 items-center px-6">
        <Brand />
      </div>
      <nav aria-label="Điều hướng chính" className="flex min-h-0 flex-1 flex-col gap-6 overflow-y-auto px-3 py-2">
        {NAV_SECTIONS.map(({ title, items }) => {
          const shown = items.filter((i) => !i.visible || i.visible(user));
          if (shown.length === 0) return null;
          return (
            <div key={title} className="flex flex-col gap-0.5">
              <p className="px-3 pb-2 text-[11px] font-semibold tracking-[0.08em] text-ink-muted uppercase">{title}</p>
              {shown.map((i) => <NavLink key={i.href} item={i} pathname={pathname} />)}
            </div>
          );
        })}
      </nav>
      {!loading && <SidebarFooter user={user} />}
    </div>
  );
}

export function Sidebar() {
  return (
    <aside className="hidden w-60 shrink-0 border-r border-line bg-shell md:block">
      <SidebarContent />
    </aside>
  );
}
