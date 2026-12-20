"use client";
// Owner: [Hoàng Anh] — trang /library: playlist của tôi + lối tắt Liked Songs / Following. US-07-AC1.

import { useState } from "react";
import { ListMusic, Plus } from "lucide-react";
import { CardGridSkeleton } from "@/components/catalog/Skeletons";
import { QueryView } from "@/components/catalog/QueryView";
import { Button } from "@/components/ui/Button";
import { CompactCard } from "@/components/ui/CompactCard";
import { EmptyState } from "@/components/ui/EmptyState";
import { CreatePlaylistModal } from "@/components/library/CreatePlaylistModal";
import { PlaylistGrid } from "@/components/library/PlaylistGrid";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { libraryService } from "@/services/library.service";
import type { PlaylistSummary } from "@/types/library";

export function LibraryView() {
  const query = useCatalogQuery("library:playlists", libraryService.myPlaylists);
  const [created, setCreated] = useState<PlaylistSummary[]>([]);
  const [open, setOpen] = useState(false);

  return (
    <div className="flex flex-col gap-8">
      <div className="flex items-center justify-between gap-4">
        <h1 className="text-2xl font-semibold tracking-tight text-ink">Thư viện</h1>
        <Button onClick={() => setOpen(true)}>
          <Plus aria-hidden className="h-4 w-4" strokeWidth={1.75} /> Tạo playlist
        </Button>
      </div>

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        <CompactCard href="/library/liked" eyebrow="Danh sách" title="Bài đã thích" />
        <CompactCard href="/library/following" eyebrow="Nghệ sĩ" title="Đang theo dõi" />
      </div>

      <section className="flex flex-col gap-4">
        <h2 className="text-lg font-semibold text-ink">Playlist của bạn</h2>
        <QueryView query={query} loading={<CardGridSkeleton />}>
          {(data) => {
            const ids = new Set(data.map((p) => p.id));
            const all = [...created.filter((p) => !ids.has(p.id)), ...data];
            return all.length === 0 ? (
              <EmptyState icon={ListMusic} title="Chưa có playlist nào"
                          description="Tạo playlist đầu tiên rồi thêm bài từ bất kỳ danh sách nhạc nào."
                          action={<Button variant="secondary" size="sm" onClick={() => setOpen(true)}>Tạo playlist</Button>} />
            ) : (
              <PlaylistGrid playlists={all} />
            );
          }}
        </QueryView>
      </section>

      <CreatePlaylistModal open={open} onClose={() => setOpen(false)} onCreated={(p) => setCreated((c) => [p, ...c])} />
    </div>
  );
}
