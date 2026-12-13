"use client";
// [SHARED] Header: ô tìm kiếm (submit sang /search?q= — trang search do Linh làm) + UserMenu.
import { useRouter } from "next/navigation";
import { useState } from "react";
import { UserMenu } from "@/components/layout/UserMenu";

export function Header() {
  const router = useRouter();
  const [q, setQ] = useState("");

  return (
    <header className="sticky top-0 z-10 flex items-center gap-3 border-b border-zinc-900 bg-black/80 px-4 py-3 backdrop-blur md:px-6">
      <form
        role="search"
        onSubmit={(e) => {
          e.preventDefault();
          const query = q.trim();
          if (query) router.push(`/search?q=${encodeURIComponent(query)}`);
        }}
        className="flex-1"
      >
        <input
          type="search"
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Tìm bài hát, nghệ sĩ, album…"
          aria-label="Tìm kiếm"
          className="w-full max-w-md rounded-full border border-zinc-800 bg-zinc-900 px-4 py-2 text-sm outline-none placeholder:text-zinc-500 focus:border-zinc-500"
        />
      </form>
      <UserMenu />
    </header>
  );
}
