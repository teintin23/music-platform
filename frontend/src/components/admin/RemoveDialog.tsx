"use client";
// Owner: [Hoàng Anh] — xác nhận gỡ / khôi phục (Rule 28, US-12-AC3, AC4, AC5).

import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Modal } from "@/components/ui/Modal";
import { adminService, type CatalogKind } from "@/services/admin.service";

const NOUN: Record<CatalogKind, string> = { songs: "bài hát", albums: "album", artists: "nghệ sĩ" };

export interface RemoveTarget {
  kind: CatalogKind;
  id: number;
  name: string;
  /** true = đang bị gỡ → hành động là khôi phục */
  removed: boolean;
}

export function RemoveDialog({ target, onClose, onDone }: {
  target: RemoveTarget | null;
  onClose: () => void;
  onDone: () => void;
}) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  function close() {
    setError(null);
    onClose();
  }

  async function confirm() {
    if (!target) return;
    setBusy(true);
    setError(null);
    try {
      if (target.removed) await adminService.restore(target.kind, target.id);
      else await adminService.remove(target.kind, target.id);
      onDone();
      close();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Thao tác thất bại.");
    } finally {
      setBusy(false);
    }
  }

  const noun = target ? NOUN[target.kind] : "";
  const restoring = target?.removed ?? false;
  const cascade =
    target?.kind === "albums" ? " Mọi bài trong album cũng bị ẩn với listener."
    : target?.kind === "artists" ? " Mọi bài có nghệ sĩ này là nghệ sĩ chính cũng bị ẩn với listener."
    : "";

  return (
    <Modal open={target !== null} onClose={close}
           title={restoring ? `Khôi phục ${noun}` : `Gỡ ${noun}`}
           footer={
             <>
               <Button variant="ghost" onClick={close} disabled={busy}>Huỷ</Button>
               <Button variant={restoring ? "primary" : "danger"} onClick={confirm} loading={busy}>
                 {restoring ? "Khôi phục" : "Gỡ"}
               </Button>
             </>
           }>
      {target && (
        <p>
          {restoring
            ? <>“<span className="text-ink">{target.name}</span>” sẽ hiện lại với listener.</>
            : <>“<span className="text-ink">{target.name}</span>” sẽ bị ẩn khỏi trang chủ, tìm kiếm, playlist và trang nghệ sĩ.{cascade} Có thể khôi phục sau.</>}
        </p>
      )}
      {error && <p role="alert" className="mt-3 text-[13px] text-danger">{error}</p>}
    </Modal>
  );
}
