"use client";
// Owner: [Hoàng Anh] — trang /library/liked. US-08 · Rule 17.
// Bài thích gần nhất ở đầu (AC1); phát cả danh sách làm queue (AC6); bỏ thích → bài rời khỏi danh sách.

import { useState } from "react";
import { Heart } from "lucide-react";
import { PlayAllButton } from "@/components/catalog/PlayAllButton";
import { SongListSkeleton } from "@/components/catalog/Skeletons";
import { QueryView } from "@/components/catalog/QueryView";
import { SongRow } from "@/components/catalog/SongRow";
import { Button } from "@/components/ui/Button";
import { EmptyState } from "@/components/ui/EmptyState";
import { AddToPlaylistButton } from "@/components/library/AddToPlaylistButton";
import { LikeButton } from "@/components/library/LikeButton";
import { libraryError } from "@/components/library/libraryError";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { libraryService } from "@/services/library.service";
import type { Page } from "@/types/common";
import type { LikedSongItem } from "@/types/library";

const PAGE_SIZE = 50;

export function LikedView() {
  const query = useCatalogQuery("library:liked", () => libraryService.liked(0, PAGE_SIZE));
  return (
    <div className="flex flex-col gap-8">
      <QueryView query={query} loading={<SongListSkeleton />}>
        {(first) => <Loaded first={first} />}
      </QueryView>
    </div>
  );
}

function Loaded({ first }: { first: Page<LikedSongItem> }) {
  const [items, setItems] = useState(first.items);
  const [page, setPage] = useState(0);
  const [hasMore, setHasMore] = useState(first.totalPages > 1);
  const [unliked, setUnliked] = useState<Set<number>>(new Set());
  const [loadingMore, setLoadingMore] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const visible = items.filter((it) => !unliked.has(it.song.id));
  const songs = visible.map((it) => it.song);

  async function loadMore() {
    setLoadingMore(true);
    setError(null);
    try {
      // Bỏ thích làm các trang sau dồn lên: bỏ qua bài đã có để không trùng.
      const next = await libraryService.liked(page + 1, PAGE_SIZE);
      setItems((cur) => {
        const seen = new Set(cur.map((x) => x.song.id));
        return [...cur, ...next.items.filter((x) => !seen.has(x.song.id))];
      });
      setPage(next.page);
      setHasMore(next.page + 1 < next.totalPages);
    } catch (err) {
      setError(libraryError(err));
    } finally {
      setLoadingMore(false);
    }
  }

  function onLikeChange(songId: number, liked: boolean) {
    setUnliked((s) => {
      const n = new Set(s);
      if (liked) n.delete(songId); else n.add(songId);
      return n;
    });
  }

  return (
    <>
      <header className="flex flex-col gap-3">
        <h1 className="text-2xl font-semibold tracking-tight text-ink">Bài đã thích</h1>
        <p className="text-[13px] text-ink-soft tabular-nums">{Math.max(first.totalItems - unliked.size, 0)} bài</p>
        <div><PlayAllButton songs={songs} /></div>
      </header>
      {visible.length === 0 ? (
        <EmptyState icon={Heart} title="Chưa thích bài nào" description="Bấm biểu tượng trái tim ở một bài hát để lưu vào đây." />
      ) : (
        <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
          {visible.map((it, i) => (
            <SongRow key={it.song.id} song={it.song} index={i} queue={songs}
                     actions={
                       <>
                         <LikeButton songId={it.song.id} onChange={(v) => onLikeChange(it.song.id, v)} />
                         <AddToPlaylistButton songId={it.song.id} />
                       </>
                     } />
          ))}
        </div>
      )}
      {error && <p role="alert" className="text-[13px] text-danger">{error}</p>}
      {hasMore && (
        <div className="flex justify-center">
          <Button variant="secondary" onClick={loadMore} loading={loadingMore}>Tải thêm</Button>
        </div>
      )}
    </>
  );
}
