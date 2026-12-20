"use client";
// [SHARED] Header 64px sticky (design-system §4.2): menu (mobile), back/forward, ô tìm kiếm, tiện ích + avatar.
// Ô tìm kiếm submit sang /search?q= (trang search do Linh làm).
// Filter pill không đặt cố định ở đây: mỗi trang tự dùng <Tabs>/<Pill> (search, charts…).
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { ChevronLeft, ChevronRight, Menu, Search, Settings } from "lucide-react";
import { IconButton } from "@/components/ui/IconButton";
import { UserMenu } from "@/components/layout/UserMenu";
import { useAuth } from "@/hooks/useAuth";

export function Header({ onOpenMenu }: { onOpenMenu: () => void }) {
  const router = useRouter();
  const { user } = useAuth();
  const [q, setQ] = useState("");

  return (
    <header className="sticky top-0 z-20 flex h-16 shrink-0 items-center gap-3 border-b border-line bg-shell/80 px-4 backdrop-blur-lg md:px-6">
      <IconButton aria-label="Mở menu" onClick={onOpenMenu} className="md:hidden">
        <Menu className="h-[18px] w-[18px]" strokeWidth={1.75} />
      </IconButton>
      <div className="hidden items-center gap-2 sm:flex">
        <IconButton aria-label="Quay lại" variant="surface" onClick={() => router.back()}>
          <ChevronLeft className="h-4 w-4" strokeWidth={1.75} />
        </IconButton>
        <IconButton aria-label="Tiến tới" variant="surface" onClick={() => router.forward()}>
          <ChevronRight className="h-4 w-4" strokeWidth={1.75} />
        </IconButton>
      </div>

      <form
        role="search"
        onSubmit={(e) => {
          e.preventDefault();
          const query = q.trim();
          if (query) router.push(`/search?q=${encodeURIComponent(query)}`);
        }}
        className="relative min-w-0 flex-1 md:max-w-md"
      >
        <Search aria-hidden strokeWidth={1.75}
                className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-ink-muted" />
        <input
          type="search"
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Tìm bài hát, nghệ sĩ, album…"
          aria-label="Tìm kiếm"
          className="h-9 w-full rounded-[10px] border border-line bg-surface pr-3 pl-9 text-sm text-ink outline-none transition-colors duration-200 placeholder:text-ink-muted hover:border-white/10 focus:border-accent/70 focus:ring-2 focus:ring-accent/20"
        />
      </form>

      <div className="ml-auto flex items-center gap-1.5">
        {user && (
          <Link href="/account" aria-label="Cài đặt tài khoản"
                className="hidden h-8 w-8 items-center justify-center rounded-full text-ink-soft transition-colors duration-200 hover:bg-surface-hover hover:text-ink sm:inline-flex">
            <Settings className="h-[18px] w-[18px]" strokeWidth={1.75} />
          </Link>
        )}
        <UserMenu />
      </div>
    </header>
  );
}
