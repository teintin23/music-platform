"use client";
// Owner: [Linh] — /search?q=
import { useSearchParams } from "next/navigation";
import { SearchBox } from "@/components/search/SearchBox";
import { SearchResults } from "@/components/search/SearchResults";

export function SearchView() {
  const q = (useSearchParams().get("q") ?? "").trim().slice(0, 100);
  return (
    <div className="flex flex-col gap-6">
      <h1 className="text-[28px] leading-tight font-bold tracking-[-0.02em] text-ink">Tìm kiếm</h1>
      <SearchBox q={q} />
      <SearchResults q={q} />
    </div>
  );
}
