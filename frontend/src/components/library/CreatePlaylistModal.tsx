"use client";
// Owner: [Hoàng Anh] — tạo playlist (US-07-AC1, Rule 15: mặc định private).

import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { libraryError } from "@/components/library/libraryError";
import { libraryService } from "@/services/library.service";
import type { PlaylistSummary } from "@/types/library";

export interface CreatePlaylistModalProps {
  open: boolean;
  onClose: () => void;
  onCreated: (playlist: PlaylistSummary) => void;
}

export function CreatePlaylistModal({ open, onClose, onCreated }: CreatePlaylistModalProps) {
  return open ? <CreateForm onClose={onClose} onCreated={onCreated} /> : null;
}

function CreateForm({ onClose, onCreated }: Omit<CreatePlaylistModalProps, "open">) {
  const [name, setName] = useState("");
  const [isPublic, setIsPublic] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function submit(e?: React.FormEvent) {
    e?.preventDefault();
    const n = name.trim();
    if (!n || n.length > 100) return setError("Tên playlist cần 1–100 ký tự.");
    setBusy(true);
    setError(null);
    try {
      const created = await libraryService.createPlaylist({ name: n, isPublic });
      onCreated(created);
      onClose();
    } catch (err) {
      setError(libraryError(err, "Không tạo được playlist."));
    } finally {
      setBusy(false);
    }
  }

  return (
    <Modal open onClose={onClose} title="Tạo playlist"
           footer={
             <>
               <Button variant="ghost" onClick={onClose} disabled={busy}>Huỷ</Button>
               <Button onClick={() => submit()} loading={busy}>Tạo</Button>
             </>
           }>
      <form onSubmit={submit} className="flex flex-col gap-4">
        <Input label="Tên playlist" value={name} maxLength={100} autoFocus error={error}
               onChange={(e) => setName(e.target.value)} />
        <label className="flex cursor-pointer items-center gap-2 text-[13px] text-ink-soft">
          <input type="checkbox" checked={isPublic} onChange={(e) => setIsPublic(e.target.checked)}
                 className="h-4 w-4 accent-accent" />
          Công khai (ai có link cũng xem được)
        </label>
      </form>
    </Modal>
  );
}
