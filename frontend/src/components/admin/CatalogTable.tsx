"use client";
// Owner: [Hoàng Anh] — bảng kiểm duyệt catalogue: tab song/album/artist, tìm kiếm, lọc đã gỡ,
// gỡ/khôi phục, sửa. US-12-AC2..AC5 · Rule 28. Dữ liệu ghi do catalog (Linh) xử lý qua admin API.

import { useCallback, useEffect, useState } from "react";
import { ChevronLeft, ChevronRight, Pencil, RotateCcw, Search, Trash2 } from "lucide-react";
import { EditSongDialog } from "@/components/admin/EditSongDialog";
import { RemoveDialog, type RemoveTarget } from "@/components/admin/RemoveDialog";
import { RenameDialog, type RenameTarget } from "@/components/admin/RenameDialog";
import { Artwork } from "@/components/ui/Artwork";
import { EmptyState } from "@/components/ui/EmptyState";
import { IconButton } from "@/components/ui/IconButton";
import { Input } from "@/components/ui/Input";
import { Spinner } from "@/components/ui/Spinner";
import { Tabs } from "@/components/ui/Tabs";
import { cn } from "@/lib/cn";
import { adminService, type CatalogKind } from "@/services/admin.service";
import type { AdminAlbumRow, AdminArtistRow, AdminSongRow } from "@/types/admin";
import type { Page } from "@/types/common";

type RemovedFilter = "all" | "active" | "removed";
type AnyRow = AdminSongRow | AdminAlbumRow | AdminArtistRow;

const KIND_TABS: { id: CatalogKind; label: string }[] = [
  { id: "songs", label: "Bài hát" },
  { id: "albums", label: "Album" },
  { id: "artists", label: "Nghệ sĩ" },
];
const FILTER_TABS: { id: RemovedFilter; label: string }[] = [
  { id: "all", label: "Tất cả" },
  { id: "active", label: "Đang hiện" },
  { id: "removed", label: "Đã gỡ" },
];
const PAGE_SIZE = 20;

const toRemoved = (f: RemovedFilter) => (f === "all" ? undefined : f === "removed");

function fetchPage(kind: CatalogKind, q: string, filter: RemovedFilter, page: number): Promise<Page<AnyRow>> {
  const query = { q, removed: toRemoved(filter), page, size: PAGE_SIZE };
  if (kind === "songs") return adminService.listSongs(query);
  if (kind === "albums") return adminService.listAlbums(query);
  return adminService.listArtists(query);
}

/** Thông tin chung để render một hàng, bất kể loại. */
function describe(kind: CatalogKind, row: AnyRow) {
  if (kind === "songs") {
    const r = row as AdminSongRow;
    return {
      id: r.song.id, name: r.song.title, cover: r.song.coverUrl, circle: false,
      sub: r.song.artists.map((a) => a.name).join(", "),
      extra: r.genres.map((g) => g.name).join(", ") || "—",
    };
  }
  if (kind === "albums") {
    const r = row as AdminAlbumRow;
    return {
      id: r.album.id, name: r.album.title, cover: r.album.coverUrl, circle: false,
      sub: r.album.artist.name, extra: `${r.album.songCount} bài`,
    };
  }
  const r = row as AdminArtistRow;
  return { id: r.artist.id, name: r.artist.name, cover: r.artist.avatarUrl, circle: true, sub: `@${r.username}`, extra: "" };
}

function formatTime(iso: string) {
  return new Date(iso).toLocaleString("vi-VN", { dateStyle: "short", timeStyle: "short" });
}

export function CatalogTable() {
  const [kind, setKind] = useState<CatalogKind>("songs");
  const [filter, setFilter] = useState<RemovedFilter>("all");
  const [input, setInput] = useState("");
  const [q, setQ] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState<Page<AnyRow> | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [reloadKey, setReloadKey] = useState(0);

  const [removeTarget, setRemoveTarget] = useState<RemoveTarget | null>(null);
  const [editSong, setEditSong] = useState<AdminSongRow | null>(null);
  const [renameTarget, setRenameTarget] = useState<RenameTarget | null>(null);

  // Gõ xong 300ms mới tìm, và quay về trang đầu
  useEffect(() => {
    const t = setTimeout(() => { setQ(input); setPage(0); }, 300);
    return () => clearTimeout(t);
  }, [input]);

  useEffect(() => {
    let alive = true;
    fetchPage(kind, q, filter, page)
      .then((res) => { if (alive) { setData(res); setError(null); } })
      .catch((err) => { if (alive) { setData(null); setError(err instanceof Error ? err.message : "Không tải được dữ liệu."); } });
    return () => { alive = false; };
  }, [kind, q, filter, page, reloadKey]);

  const reload = useCallback(() => setReloadKey((k) => k + 1), []);
  const loading = data === null && error === null;

  function switchKind(k: CatalogKind) {
    setKind(k);
    setPage(0);
    setData(null);
    setError(null);
  }

  function switchFilter(f: RemovedFilter) {
    setFilter(f);
    setPage(0);
  }

  function edit(row: AnyRow) {
    if (kind === "songs") setEditSong(row as AdminSongRow);
    else {
      const d = describe(kind, row);
      setRenameTarget({ kind, id: d.id, name: d.name });
    }
  }

  return (
    <div className="flex flex-col gap-4">
      <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <Tabs tabs={KIND_TABS} value={kind} onChange={switchKind} />
        <Tabs tabs={FILTER_TABS} value={filter} onChange={switchFilter} />
      </div>
      <div className="max-w-md">
        <Input icon={Search} placeholder="Tìm theo tên…" aria-label="Tìm kiếm" value={input}
               onChange={(e) => setInput(e.target.value)} />
      </div>

      {loading && <Spinner />}
      {error && (
        <EmptyState tone="error" title="Không tải được danh sách" description={error} />
      )}
      {data && data.items.length === 0 && (
        <EmptyState title="Không có kết quả" description="Thử từ khoá hoặc bộ lọc khác." />
      )}

      {data && data.items.length > 0 && (
        <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
          <div className="hidden grid-cols-[minmax(0,2fr)_minmax(0,1.2fr)_minmax(0,1.4fr)_5.5rem] gap-3 px-2 py-2 text-[11px] font-semibold tracking-[0.08em] text-ink-muted uppercase md:grid">
            <span>Tên</span>
            <span>{kind === "songs" ? "Genre" : kind === "albums" ? "Số bài" : ""}</span>
            <span>Trạng thái</span>
            <span className="text-right">Thao tác</span>
          </div>
          {data.items.map((row) => {
            const d = describe(kind, row);
            const removed = row.removedTime !== null;
            return (
              <div key={d.id}
                   className="grid grid-cols-[minmax(0,1fr)_auto] items-center gap-3 rounded-lg px-2 py-1.5 transition-colors duration-200 hover:bg-surface md:grid-cols-[minmax(0,2fr)_minmax(0,1.2fr)_minmax(0,1.4fr)_5.5rem]">
                <div className={cn("flex min-w-0 items-center gap-3", removed && "opacity-60")}>
                  <Artwork src={d.cover} alt={d.name} seed={d.name} shape={d.circle ? "circle" : "rounded"}
                           className="h-9 w-9 shrink-0" />
                  <div className="min-w-0">
                    <p className="truncate text-sm font-medium text-ink">{d.name}</p>
                    <p className="truncate text-xs text-ink-soft">{d.sub}</p>
                  </div>
                </div>
                <span className="hidden truncate text-[13px] text-ink-soft md:block">{d.extra}</span>
                <span className="hidden text-[13px] md:block">
                  {removed ? (
                    <span className="text-danger">
                      Đã gỡ <span className="text-ink-muted tabular-nums">
                        · admin #{row.removedBy} · {formatTime(row.removedTime!)}
                      </span>
                    </span>
                  ) : (
                    <span className="text-ink-soft">Đang hiện</span>
                  )}
                </span>
                <div className="flex justify-end gap-1">
                  <IconButton aria-label={`Sửa ${d.name}`} onClick={() => edit(row)}>
                    <Pencil className="h-4 w-4" strokeWidth={1.75} />
                  </IconButton>
                  <IconButton aria-label={removed ? `Khôi phục ${d.name}` : `Gỡ ${d.name}`}
                              onClick={() => setRemoveTarget({ kind, id: d.id, name: d.name, removed })}
                              className={removed ? undefined : "hover:text-danger"}>
                    {removed
                      ? <RotateCcw className="h-4 w-4" strokeWidth={1.75} />
                      : <Trash2 className="h-4 w-4" strokeWidth={1.75} />}
                  </IconButton>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-end gap-2 text-[13px] text-ink-soft">
          <span className="tabular-nums">Trang {data.page + 1}/{data.totalPages} · {data.totalItems} mục</span>
          <IconButton variant="surface" aria-label="Trang trước" disabled={page === 0}
                      onClick={() => setPage((p) => p - 1)}>
            <ChevronLeft className="h-4 w-4" strokeWidth={1.75} />
          </IconButton>
          <IconButton variant="surface" aria-label="Trang sau" disabled={page + 1 >= data.totalPages}
                      onClick={() => setPage((p) => p + 1)}>
            <ChevronRight className="h-4 w-4" strokeWidth={1.75} />
          </IconButton>
        </div>
      )}

      <RemoveDialog target={removeTarget} onClose={() => setRemoveTarget(null)} onDone={reload} />
      <EditSongDialog row={editSong} onClose={() => setEditSong(null)} onDone={reload} />
      <RenameDialog target={renameTarget} onClose={() => setRenameTarget(null)} onDone={reload} />
    </div>
  );
}
