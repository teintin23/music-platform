"use client";
// [SHARED] Góc phải header: nút đăng nhập/đăng ký, hoặc menu tài khoản.
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useRef, useState } from "react";
import { useAuth } from "@/hooks/useAuth";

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
    document.addEventListener("mousedown", close);
    return () => document.removeEventListener("mousedown", close);
  }, [open]);

  if (loading) return <span className="h-8 w-8 animate-pulse rounded-full bg-zinc-800" aria-label="Đang tải" />;

  if (!user) {
    return (
      <div className="flex items-center gap-2">
        <Link href="/register" className="rounded-full px-3 py-1.5 text-sm font-semibold text-zinc-300 hover:text-white">
          Đăng ký
        </Link>
        <Link href="/login" className="rounded-full bg-white px-4 py-1.5 text-sm font-semibold text-black hover:bg-zinc-200">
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
        className="flex items-center gap-2 rounded-full bg-zinc-900 py-1 pl-1 pr-3 text-sm hover:bg-zinc-800"
      >
        <span className="flex h-7 w-7 items-center justify-center rounded-full bg-emerald-600 font-semibold uppercase">
          {user.username.charAt(0)}
        </span>
        <span className="max-w-32 truncate">{user.username}</span>
      </button>
      {open && (
        <div role="menu" className="absolute right-0 z-20 mt-2 w-48 overflow-hidden rounded-xl border border-zinc-800 bg-zinc-900 py-1 shadow-xl">
          <p className="truncate px-4 py-2 text-xs text-zinc-500">{user.email}</p>
          <Link role="menuitem" href="/account" onClick={() => setOpen(false)}
                className="block px-4 py-2 text-sm hover:bg-zinc-800">
            Tài khoản
          </Link>
          <button
            role="menuitem"
            type="button"
            onClick={async () => {
              setOpen(false);
              await logout();
              router.replace("/");
            }}
            className="block w-full px-4 py-2 text-left text-sm hover:bg-zinc-800"
          >
            Đăng xuất
          </button>
        </div>
      )}
    </div>
  );
}
