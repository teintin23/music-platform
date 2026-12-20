"use client";
// Owner: [Hoàng Anh] — quản lý genre: thêm, đổi tên, xoá. US-12-AC7, AC8 · Rule 11.

import { useCallback, useEffect, useState } from "react";
import { Check, Pencil, Plus, Trash2, X } from "lucide-react";
import { Button } from "@/components/ui/Button";
import { EmptyState } from "@/components/ui/EmptyState";
import { IconButton } from "@/components/ui/IconButton";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { HttpError } from "@/services/http";
import { adminService } from "@/services/admin.service";
import type { GenreAdminRow } from "@/types/admin";

function genreError(err: unknown, fallback: string): string {
  if (err instanceof HttpError) {
    if (err.body?.code === "GENRE_NAME_TAKEN") return "Tên genre này đã tồn tại.";
    if (err.body?.code === "GENRE_IN_USE") return "Genre còn bài hát đang dùng nên không xoá được.";
  }
  return err instanceof Error ? err.message : fallback;
}

function validName(name: string): string | null {
  const v = name.trim();
  return v.length >= 1 && v.length <= 50 ? null : "Tên genre 1–50 ký tự.";
}

export function GenreManager() {
  const [rows, setRows] = useState<GenreAdminRow[] | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [newName, setNewName] = useState("");
  const [createError, setCreateError] = useState<string | null>(null);
  const [creating, setCreating] = useState(false);
  const [editing, setEditing] = useState<{ id: number; name: string; error?: string; busy?: boolean } | null>(null);
  const [deleting, setDeleting] = useState<GenreAdminRow | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);
  const [deleteBusy, setDeleteBusy] = useState(false);

  const load = useCallback(() => {
    adminService.listGenres()
      .then((list) => { setRows([...list].sort((a, b) => a.name.localeCompare(b.name))); setLoadError(null); })
      .catch((err) => setLoadError(err instanceof Error ? err.message : "Không tải được genre."));
  }, []);

  useEffect(load, [load]);

  async function create(e: React.FormEvent) {
    e.preventDefault();
    const invalid = validName(newName);
    if (invalid) return setCreateError(invalid);
    setCreating(true);
    setCreateError(null);
    try {
      await adminService.createGenre({ name: newName.trim() });
      setNewName("");
      load();
    } catch (err) {
      setCreateError(genreError(err, "Không tạo được genre."));
    } finally {
      setCreating(false);
    }
  }

  async function rename() {
    if (!editing) return;
    const invalid = validName(editing.name);
    if (invalid) return setEditing({ ...editing, error: invalid });
    setEditing({ ...editing, busy: true, error: undefined });
    try {
      await adminService.renameGenre(editing.id, { name: editing.name.trim() });
      setEditing(null);
      load();
    } catch (err) {
      setEditing({ ...editing, busy: false, error: genreError(err, "Không đổi được tên.") });
    }
  }

  async function remove() {
    if (!deleting) return;
    setDeleteBusy(true);
    setDeleteError(null);
    try {
      await adminService.deleteGenre(deleting.id);
      setDeleting(null);
      load();
    } catch (err) {
      setDeleteError(genreError(err, "Không xoá được genre."));
    } finally {
      setDeleteBusy(false);
    }
  }

  function closeDelete() {
    setDeleting(null);
    setDeleteError(null);
  }

  return (
    <div className="flex max-w-2xl flex-col gap-4">
      <form onSubmit={create} className="flex items-start gap-2">
        <div className="flex-1">
          <Input placeholder="Tên genre mới" aria-label="Tên genre mới" value={newName} maxLength={50}
                 error={createError} onChange={(e) => setNewName(e.target.value)} />
        </div>
        <Button type="submit" loading={creating} className="h-10">
          <Plus className="h-4 w-4" strokeWidth={1.75} /> Thêm
        </Button>
      </form>

      {rows === null && !loadError && <Spinner />}
      {loadError && <EmptyState tone="error" title="Không tải được genre" description={loadError} />}
      {rows && rows.length === 0 && <EmptyState title="Chưa có genre nào" />}

      {rows && rows.length > 0 && (
        <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
          {rows.map((g) => (
            <div key={g.id}
                 className="grid grid-cols-[minmax(0,1fr)_5rem_5.5rem] items-center gap-3 rounded-lg px-2 py-1.5 transition-colors duration-200 hover:bg-surface">
              {editing?.id === g.id ? (
                <form className="col-span-2" onSubmit={(e) => { e.preventDefault(); void rename(); }}>
                  <Input aria-label={`Tên mới cho ${g.name}`} value={editing.name} maxLength={50} autoFocus
                         error={editing.error} onChange={(e) => setEditing({ ...editing, name: e.target.value })} />
                </form>
              ) : (
                <>
                  <span className="truncate text-sm font-medium text-ink">{g.name}</span>
                  <span className="text-right text-[13px] text-ink-muted tabular-nums">{g.songCount} bài</span>
                </>
              )}
              <div className="flex justify-end gap-1">
                {editing?.id === g.id ? (
                  <>
                    <IconButton aria-label="Lưu tên" onClick={() => void rename()} disabled={editing.busy}>
                      <Check className="h-4 w-4" strokeWidth={1.75} />
                    </IconButton>
                    <IconButton aria-label="Huỷ đổi tên" onClick={() => setEditing(null)}>
                      <X className="h-4 w-4" strokeWidth={1.75} />
                    </IconButton>
                  </>
                ) : (
                  <>
                    <IconButton aria-label={`Đổi tên ${g.name}`} onClick={() => setEditing({ id: g.id, name: g.name })}>
                      <Pencil className="h-4 w-4" strokeWidth={1.75} />
                    </IconButton>
                    <IconButton aria-label={`Xoá ${g.name}`} className="hover:text-danger" onClick={() => setDeleting(g)}>
                      <Trash2 className="h-4 w-4" strokeWidth={1.75} />
                    </IconButton>
                  </>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal open={deleting !== null} onClose={closeDelete} title="Xoá genre"
             footer={
               <>
                 <Button variant="ghost" onClick={closeDelete} disabled={deleteBusy}>Huỷ</Button>
                 <Button variant="danger" onClick={remove} loading={deleteBusy}>Xoá</Button>
               </>
             }>
        {deleting && (
          <p>
            Xoá genre “<span className="text-ink">{deleting.name}</span>”?
            {deleting.songCount > 0 && ` Genre đang được ${deleting.songCount} bài dùng nên sẽ không xoá được.`}
          </p>
        )}
        {deleteError && <p role="alert" className="mt-3 text-[13px] text-danger">{deleteError}</p>}
      </Modal>
    </div>
  );
}
