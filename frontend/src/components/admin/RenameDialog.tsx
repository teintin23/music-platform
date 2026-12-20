"use client";
// Owner: [Hoàng Anh] — admin đổi tên album / nghệ sĩ (docs/api/admin.md PATCH albums|artists/{id}).

import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { adminService } from "@/services/admin.service";

export interface RenameTarget {
  kind: "albums" | "artists";
  id: number;
  name: string;
}

const MAX = { albums: 150, artists: 100 } as const;

export function RenameDialog({ target, onClose, onDone }: {
  target: RenameTarget | null;
  onClose: () => void;
  onDone: () => void;
}) {
  return target ? <RenameForm key={`${target.kind}-${target.id}`} target={target} onClose={onClose} onDone={onDone} /> : null;
}

function RenameForm({ target, onClose, onDone }: { target: RenameTarget; onClose: () => void; onDone: () => void }) {
  const [name, setName] = useState(target.name);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const max = MAX[target.kind];

  async function save(e?: React.FormEvent) {
    e?.preventDefault();
    const v = name.trim();
    if (!v || v.length > max) return setError(`Tên 1–${max} ký tự.`);
    setBusy(true);
    setError(null);
    try {
      if (target.kind === "albums") await adminService.updateAlbum(target.id, { title: v });
      else await adminService.updateArtist(target.id, { artistName: v });
      onDone();
      onClose();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không lưu được.");
    } finally {
      setBusy(false);
    }
  }

  return (
    <Modal open onClose={onClose} title={target.kind === "albums" ? "Đổi tên album" : "Đổi tên nghệ sĩ"}
           footer={
             <>
               <Button variant="ghost" onClick={onClose} disabled={busy}>Huỷ</Button>
               <Button onClick={() => save()} loading={busy}>Lưu</Button>
             </>
           }>
      <form onSubmit={save} className="flex flex-col gap-3">
        <Input label={target.kind === "albums" ? "Tên album" : "Tên nghệ sĩ"} value={name} maxLength={max}
               error={error} onChange={(e) => setName(e.target.value)} />
      </form>
    </Modal>
  );
}
