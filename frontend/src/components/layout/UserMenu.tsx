"use client";
// [SHARED] Góc phải header: nút đăng nhập/đăng ký, hoặc avatar (chấm online) mở menu tài khoản.
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useRef, useState } from "react";
import { LogOut, UserRound } from "lucide-react";
import { Avatar } from "@/components/ui/Avatar";
import { useAuth } from "@/hooks/useAuth";

const ITEM = "flex w-full items-center gap-2.5 rounded-lg px-3 py-2 text-left text-sm text-ink-soft transition-colors duration-200 hover:bg-surface-hover hover:text-ink";

export function UserMenu() {
  const { user, loading, logout } = useAuth();
  const router = useRouter();
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!open) return;
    const close = (e: MouseEvent) => {
      if (ref.current && !ref.current.contains(e.target as Node)) setOpen(false);
    };
    const esc = (e: KeyboardEvent) => e.key === "Escape" && setOpen(false);
    document.addEventListener("mousedown", close);
    document.addEventListener("keydown", esc);
    return () => {
      document.removeEventListener("mousedown", close);
      document.removeEventListener("keydown", esc);
    };
  }, [open]);

  if (loading) return <span className="h-8 w-8 animate-pulse rounded-full bg-surface" aria-label="Đang tải" />;

  if (!user) {
    return (
      <div className="flex items-center gap-1.5">
        <Link href="/register"
              className="hidden h-8 items-center rounded-lg px-3 text-[13px] font-medium text-ink-soft transition-colors duration-200 hover:bg-surface-hover hover:text-ink sm:inline-flex">
          Đăng ký
        </Link>
        <Link href="/login"
              className="inline-flex h-8 items-center rounded-lg bg-accent px-3.5 text-[13px] font-medium text-white transition-colors duration-200 hover:bg-accent-hover">
          Đăng nhập
        </Link>
      </div>
    );
  }

  return (
    <div ref={ref} className="relative">
      <button
        type="button"
        onClick={() => setOpen((o) => !o)}
        aria-haspopup="menu"
        aria-expanded={open}
        aria-label={`Tài khoản ${user.username}`}
        className="rounded-full transition-opacity duration-200 hover:opacity-90 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent"
      >
        <Avatar name={user.username} online />
      </button>
      {open && (
        <div role="menu" className="absolute right-0 z-30 mt-2 w-56 rounded-xl border border-line bg-shell p-1.5 shadow-2xl">
          <div className="px-3 py-2">
            <p className="truncate text-sm font-medium text-ink">{user.username}</p>
            <p className="truncate text-xs text-ink-muted">{user.email}</p>
          </div>
          <div className="my-1 h-px bg-line" />
          <Link role="menuitem" href="/account" onClick={() => setOpen(false)} className={ITEM}>
            <UserRound aria-hidden className="h-4 w-4" strokeWidth={1.75} /> Tài khoản
          </Link>
          <button
            role="menuitem"
            type="button"
            onClick={async () => {
              setOpen(false);
              await logout();
              router.replace("/");
            }}
            className={ITEM}
          >
            <LogOut aria-hidden className="h-4 w-4" strokeWidth={1.75} /> Đăng xuất
          </button>
        </div>
      )}
    </div>
  );
}
