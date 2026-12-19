"use client";
// Owner: [Hoàng Anh] — admin sửa tên + genre của bài (US-12, Rule 5: phải còn ít nhất 1 genre).

import { useEffect, useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { pillClass } from "@/components/ui/Pill";
import { HttpError } from "@/services/http";
import { adminService } from "@/services/admin.service";
import type { AdminSongRow, GenreAdminRow } from "@/types/admin";

export function EditSongDialog({ row, onClose, onDone }: {
  row: AdminSongRow | null;
  onClose: () => void;
  onDone: () => void;
}) {
  // key theo bài: mỗi lần mở bài khác thì state khởi tạo lại từ row
  return row ? <EditSongForm key={row.song.id} row={row} onClose={onClose} onDone={onDone} /> : null;
}

function EditSongForm({ row, onClose, onDone }: { row: AdminSongRow; onClose: () => void; onDone: () => void }) {
  const [title, setTitle] = useState(row.song.title);
  const [genreIds, setGenreIds] = useState<number[]>(row.genres.map((g) => g.id));
  const [genres, setGenres] = useState<GenreAdminRow[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    let alive = true;
    adminService.listGenres()
      .then((list) => alive && setGenres([...list].sort((a, b) => a.name.localeCompare(b.name))))
      .catch(() => alive && setError("Không tải được danh sách genre."));
    return () => { alive = false; };
  }, []);

  const toggle = (id: number) =>
    setGenreIds((ids) => (ids.includes(id) ? ids.filter((x) => x !== id) : [...ids, id]));

  async function save() {
    const t = title.trim();
    if (!t || t.length > 150) return setError("Tên bài 1–150 ký tự.");
    if (genreIds.length === 0) return setError("Bài phải có ít nhất 1 genre.");
    setBusy(true);
    setError(null);
    try {
      await adminService.updateSong(row.song.id, { title: t, genreIds });
      onDone();
      onClose();
    } catch (err) {
      setError(err instanceof HttpError && err.body?.code === "GENRE_REQUIRED"
        ? "Bài phải có ít nhất 1 genre."
        : err instanceof Error ? err.message : "Không lưu được.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <Modal open onClose={onClose} title="Sửa bài hát"
           footer={
             <>
               <Button variant="ghost" onClick={onClose} disabled={busy}>Huỷ</Button>
               <Button onClick={save} loading={busy}>Lưu</Button>
             </>
           }>
      <div className="flex flex-col gap-4">
        <Input label="Tên bài" value={title} onChange={(e) => setTitle(e.target.value)} maxLength={150} />
        <div className="flex flex-col gap-1.5">
          <p className="text-[13px] font-medium text-ink-soft">Genre <span className="text-ink-muted">(ít nhất 1)</span></p>
          {genres === null ? (
            <p className="text-[13px] text-ink-muted">Đang tải…</p>
          ) : (
            <div className="flex max-h-40 flex-wrap gap-2 overflow-y-auto">
              {genres.map((g) => (
                <button key={g.id} type="button" aria-pressed={genreIds.includes(g.id)}
                        onClick={() => toggle(g.id)} className={pillClass(genreIds.includes(g.id))}>
                  {g.name}
                </button>
              ))}
            </div>
          )}
        </div>
        {error && <p role="alert" className="text-[13px] text-danger">{error}</p>}
      </div>
    </Modal>
  );
}
