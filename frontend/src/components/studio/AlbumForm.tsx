"use client";
// Owner: [Linh] — US-13-AC1, AC2: tạo hoặc sửa album (có ảnh bìa).
import { useId, useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { errorMessage } from "@/components/catalog/errorMessage";
import { FileField } from "@/components/studio/FileField";
import { FormError } from "@/components/studio/FormError";
import { COVER_MAX_BYTES, IMAGE_ACCEPT, TITLE_MAX, checkImage } from "@/components/studio/limits";
import { studioService } from "@/services/studio.service";
import type { AlbumSummary } from "@/types/catalog";

export interface AlbumFormProps {
  /** Không có = tạo album mới */
  album?: AlbumSummary;
  onClose: () => void;
  onSaved: () => void;
}

export function AlbumForm({ album, onClose, onSaved }: AlbumFormProps) {
  const formId = useId();
  const [title, setTitle] = useState(album?.title ?? "");
  const [cover, setCover] = useState<File | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const coverError = cover && checkImage(cover, COVER_MAX_BYTES);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (coverError) return;
    setError(null);
    setSubmitting(true);
    try {
      const fields = { title: title.trim(), cover };
      await (album ? studioService.updateAlbum(album.id, fields) : studioService.createAlbum(fields));
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
      setSubmitting(false);
    }
  }

  return (
    <Modal open onClose={onClose} title={album ? "Sửa album" : "Tạo album"}
           footer={
             <>
               <Button variant="ghost" onClick={onClose}>Huỷ</Button>
               <Button type="submit" form={formId} loading={submitting} disabled={!title.trim() || !!coverError}>Lưu</Button>
             </>
           }>
      <form id={formId} onSubmit={onSubmit} className="flex flex-col gap-4">
        <Input label="Tên album" value={title} onChange={(e) => setTitle(e.target.value)} maxLength={TITLE_MAX} required />
        <FileField label={album ? "Đổi ảnh bìa (không bắt buộc)" : "Ảnh bìa (không bắt buộc)"} accept={IMAGE_ACCEPT}
                   hint="JPEG, PNG, WebP hoặc GIF" error={coverError} onSelect={setCover} />
        <FormError message={error} />
      </form>
    </Modal>
  );
}
