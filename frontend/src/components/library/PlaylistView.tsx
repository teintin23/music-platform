"use client";
// Owner: [Hoàng Anh] — trang /playlists/[id]. US-07 · Rules 15-16.
// Chủ playlist: đổi tên, công khai/riêng tư, xoá, sắp xếp bằng nút lên/xuống (PUT order), gỡ bài.
// Người khác: xem playlist public, không có nút sửa (US-07-AC3); playlist private → 404.

import { useState } from "react";
import { useRouter } from "next/navigation";
import { ListMusic } from "lucide-react";
import { DetailSkeleton } from "@/components/catalog/Skeletons";
import { QueryView } from "@/components/catalog/QueryView";
import { EmptyState } from "@/components/ui/EmptyState";
import { libraryError } from "@/components/library/libraryError";
import { PlaylistHeader } from "@/components/library/PlaylistHeader";
import { PlaylistSongList } from "@/components/library/PlaylistSongList";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { useAuth } from "@/hooks/useAuth";
import { libraryService } from "@/services/library.service";
import type { PlaylistDetail, PlaylistSongItem } from "@/types/library";

export function PlaylistView({ playlistId }: { playlistId: string }) {
  const id = Number(playlistId);
  // http() tự gắn token: chủ playlist xem được cả playlist private của mình.
  const query = useCatalogQuery(`playlist:${id}`, () => libraryService.playlist(id));
  return (
    <QueryView query={query} loading={<DetailSkeleton />}>
      {(data) => <Loaded key={data.id} initial={data} />}
    </QueryView>
  );
}

const renumber = (items: PlaylistSongItem[]) => items.map((it, i) => ({ ...it, position: i + 1 }));

function Loaded({ initial }: { initial: PlaylistDetail }) {
  const { user } = useAuth();
  const router = useRouter();
  const [playlist, setPlaylist] = useState(initial);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const owner = user?.id === playlist.owner.id;
  const songs = playlist.songs.map((s) => s.song);

  /** Cập nhật ngay trên màn hình, lỗi thì trả lại như cũ. */
  async function optimistic(next: PlaylistDetail, call: () => Promise<unknown>) {
    const prev = playlist;
    setPlaylist(next);
    setBusy(true);
    setError(null);
    try {
      await call();
    } catch (err) {
      setPlaylist(prev);
      setError(libraryError(err));
    } finally {
      setBusy(false);
    }
  }

  function move(index: number, delta: -1 | 1) {
    const items = [...playlist.songs];
    const [it] = items.splice(index, 1);
    items.splice(index + delta, 0, it);
    const next = { ...playlist, songs: renumber(items) };
    void optimistic(next, () => libraryService.reorder(playlist.id, items.map((x) => x.song.id)));
  }

  function remove(songId: number) {
    const items = renumber(playlist.songs.filter((x) => x.song.id !== songId));
    const next = { ...playlist, songs: items, songCount: items.length, coverUrl: items[0]?.song.coverUrl ?? null };
    void optimistic(next, () => libraryService.removeSong(playlist.id, songId));
  }

  async function rename(name: string) {
    const s = await libraryService.updatePlaylist(playlist.id, { name });
    setPlaylist((p) => ({ ...p, name: s.name }));
  }

  async function togglePublic() {
    try {
      const s = await libraryService.updatePlaylist(playlist.id, { isPublic: !playlist.isPublic });
      setPlaylist((p) => ({ ...p, isPublic: s.isPublic }));
    } catch (err) {
      setError(libraryError(err));
    }
  }

  async function remove_() {
    await libraryService.deletePlaylist(playlist.id);
    router.push("/library");
  }

  return (
    <div className="flex flex-col gap-8">
      <PlaylistHeader playlist={playlist} songs={songs}
                      {...(owner ? { onRename: rename, onTogglePublic: togglePublic, onDelete: remove_ } : {})} />
      {error && <p role="alert" className="text-[13px] text-danger">{error}</p>}
      {playlist.songs.length === 0 ? (
        <EmptyState icon={ListMusic} title="Playlist chưa có bài nào"
                    description={owner ? "Bấm nút “Thêm vào playlist” ở bất kỳ bài hát nào để thêm vào đây." : undefined} />
      ) : (
        <PlaylistSongList items={playlist.songs} busy={busy}
                          {...(owner ? { onMove: move, onRemove: remove } : {})} />
      )}
    </div>
  );
}
