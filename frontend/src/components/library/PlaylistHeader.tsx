"use client";
// Owner: [Hoàng Anh] — đầu trang playlist: ảnh bìa (bài đầu, Rule 15), tên, chủ, nút sửa cho chủ playlist.

import { useState } from "react";
import { Globe, Lock, Pencil, Trash2 } from "lucide-react";
import { PlayAllButton } from "@/components/catalog/PlayAllButton";
import { Artwork } from "@/components/ui/Artwork";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { libraryError } from "@/components/library/libraryError";
import type { SongSummary } from "@/types/catalog";
import type { PlaylistSummary } from "@/types/library";

export interface PlaylistHeaderProps {
  playlist: PlaylistSummary;
  songs: SongSummary[];
  /** Có = chủ playlist (US-07-AC3: người khác không thấy nút sửa). */
  onRename?: (name: string) => Promise<void>;
  onTogglePublic?: () => Promise<void>;
  onDelete?: () => Promise<void>;
}

export function PlaylistHeader({ playlist, songs, onRename, onTogglePublic, onDelete }: PlaylistHeaderProps) {
  const [dialog, setDialog] = useState<"rename" | "delete" | null>(null);
  const [toggling, setToggling] = useState(false);
  const editable = !!onRename;
  const Visibility = playlist.isPublic ? Globe : Lock;

  async function toggle() {
    setToggling(true);
    try {
      await onTogglePublic?.();
    } finally {
      setToggling(false);
    }
  }

  return (
    <header className="flex flex-col gap-6 md:flex-row md:items-end">
      <Artwork src={playlist.coverUrl} alt={playlist.name} seed={playlist.name} className="h-32 w-32 shrink-0 md:h-40 md:w-40" />
      <div className="flex min-w-0 flex-col gap-3">
        <p className="flex items-center gap-1.5 text-xs text-ink-soft">
          <Visibility aria-hidden className="h-3.5 w-3.5" strokeWidth={1.75} />
          {playlist.isPublic ? "Playlist công khai" : "Playlist riêng tư"}
        </p>
        <h1 className="truncate text-2xl font-semibold tracking-tight text-ink md:text-3xl">{playlist.name}</h1>
        <p className="text-[13px] text-ink-soft">
          {playlist.owner.username} · <span className="tabular-nums">{playlist.songCount}</span> bài
        </p>
        <div className="flex flex-wrap items-center gap-2">
          <PlayAllButton songs={songs} />
          {editable && (
            <>
              <Button variant="secondary" onClick={() => setDialog("rename")}>
                <Pencil aria-hidden className="h-4 w-4" strokeWidth={1.75} /> Đổi tên
              </Button>
              <Button variant="secondary" onClick={toggle} loading={toggling}>
                {playlist.isPublic ? "Chuyển riêng tư" : "Công khai"}
              </Button>
              <Button variant="ghost" onClick={() => setDialog("delete")}>
                <Trash2 aria-hidden className="h-4 w-4" strokeWidth={1.75} /> Xoá
              </Button>
            </>
          )}
        </div>
      </div>
      {dialog === "rename" && onRename && (
        <RenameDialog initial={playlist.name} onClose={() => setDialog(null)} onSave={onRename} />
      )}
      {dialog === "delete" && onDelete && (
        <DeleteDialog name={playlist.name} onClose={() => setDialog(null)} onDelete={onDelete} />
      )}
    </header>
  );
}

function RenameDialog({ initial, onClose, onSave }: { initial: string; onClose: () => void; onSave: (name: string) => Promise<void> }) {
  const [name, setName] = useState(initial);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function save(e?: React.FormEvent) {
    e?.preventDefault();
    const n = name.trim();
    if (!n || n.length > 100) return setError("Tên playlist cần 1–100 ký tự.");
    setBusy(true);
    try {
      await onSave(n);
      onClose();
    } catch (err) {
      setError(libraryError(err, "Không đổi được tên."));
      setBusy(false);
    }
  }

  return (
    <Modal open onClose={onClose} title="Đổi tên playlist"
           footer={<><Button variant="ghost" onClick={onClose} disabled={busy}>Huỷ</Button><Button onClick={() => save()} loading={busy}>Lưu</Button></>}>
      <form onSubmit={save}>
        <Input label="Tên playlist" value={name} maxLength={100} autoFocus error={error} onChange={(e) => setName(e.target.value)} />
      </form>
    </Modal>
  );
}

function DeleteDialog({ name, onClose, onDelete }: { name: string; onClose: () => void; onDelete: () => Promise<void> }) {
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function confirm() {
    setBusy(true);
    try {
      await onDelete();
    } catch (err) {
      setError(libraryError(err, "Không xoá được playlist."));
      setBusy(false);
    }
  }

  return (
    <Modal open onClose={onClose} title="Xoá playlist"
           footer={<><Button variant="ghost" onClick={onClose} disabled={busy}>Huỷ</Button><Button variant="danger" onClick={confirm} loading={busy}>Xoá</Button></>}>
      <p className="text-sm text-ink-soft">Xoá playlist “{name}”? Thao tác này không hoàn tác được.</p>
      {error && <p role="alert" className="mt-3 text-[13px] text-danger">{error}</p>}
    </Modal>
  );
}
