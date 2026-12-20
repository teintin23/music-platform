"use client";
// Owner: [Hoàng Anh] — nút "Trở thành artist" ở /account (US-02, US-03 · Rules 1, 4).
// Gọi studioService.createProfile của Linh rồi làm mới me: artistId có giá trị, không cần đăng nhập lại.

import { useState } from "react";
import { errorMessage } from "@/components/catalog/errorMessage";
import { ARTIST_NAME_MAX } from "@/components/studio/limits";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { useAuth } from "@/hooks/useAuth";
import { studioService } from "@/services/studio.service";

export function BecomeArtistButton({ defaultName }: { defaultName: string }) {
  const [open, setOpen] = useState(false);
  return (
    <>
      <Button onClick={() => setOpen(true)}>Trở thành artist</Button>
      {open && <BecomeArtistDialog defaultName={defaultName} onClose={() => setOpen(false)} />}
    </>
  );
}

function BecomeArtistDialog({ defaultName, onClose }: { defaultName: string; onClose: () => void }) {
  const { refresh } = useAuth();
  const [name, setName] = useState(defaultName);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function submit(e?: React.FormEvent) {
    e?.preventDefault();
    if (!name.trim()) return setError("Hãy nhập nghệ danh.");
    setBusy(true);
    setError(null);
    try {
      await studioService.createProfile({ artistName: name.trim() });
      await refresh();
      onClose();
    } catch (err) {
      setError(errorMessage(err));
      setBusy(false);
    }
  }

  return (
    <Modal open onClose={onClose} title="Trở thành artist"
           footer={
             <>
               <Button variant="ghost" onClick={onClose} disabled={busy}>Huỷ</Button>
               <Button onClick={() => submit()} loading={busy} disabled={!name.trim()}>Tạo hồ sơ nghệ sĩ</Button>
             </>
           }>
      <form onSubmit={submit} className="flex flex-col gap-3">
        <p className="text-[13px] text-ink-soft">Bạn vẫn dùng tài khoản này để nghe nhạc như bình thường.</p>
        <Input label="Nghệ danh" value={name} maxLength={ARTIST_NAME_MAX} autoFocus error={error}
               onChange={(e) => setName(e.target.value)} />
      </form>
    </Modal>
  );
}
