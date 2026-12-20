"use client";
// Owner: [Linh] — US-13-AC3: sửa tên, thể loại, album, nghệ sĩ góp mặt.
import { useId, useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Modal } from "@/components/ui/Modal";
import { errorMessage } from "@/components/catalog/errorMessage";
import { AlbumSelect } from "@/components/studio/AlbumSelect";
import { FeaturedPicker, type FeaturedArtist } from "@/components/studio/FeaturedPicker";
import { FormError } from "@/components/studio/FormError";
import { GenrePicker } from "@/components/studio/GenrePicker";
import { TITLE_MAX } from "@/components/studio/limits";
import { studioService } from "@/services/studio.service";
import type { StudioSong } from "@/types/catalog";

export interface EditSongDialogProps {
  song: StudioSong;
  onClose: () => void;
  onSaved: () => void;
}

export function EditSongDialog({ song, onClose, onSaved }: EditSongDialogProps) {
  const formId = useId();
  const [title, setTitle] = useState(song.title);
  const [genreIds, setGenreIds] = useState(song.genres.map((g) => g.id));
  const [albumId, setAlbumId] = useState(song.album?.id ?? null);
  const [featured, setFeatured] = useState<FeaturedArtist[]>(song.artists.filter((a) => a.role === "featured"));
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (genreIds.length === 0) return setError("Hãy chọn ít nhất một thể loại.");
    setError(null);
    setSubmitting(true);
    try {
      await studioService.updateSong(song.id, {
        title: title.trim(), genreIds, albumId, featuredArtistIds: featured.map((a) => a.id),
      });
      onSaved();
    } catch (err) {
      setError(errorMessage(err));
      setSubmitting(false);
    }
  }

  return (
    <Modal open onClose={onClose} title="Sửa bài hát"
           footer={
             <>
               <Button variant="ghost" onClick={onClose}>Huỷ</Button>
               <Button type="submit" form={formId} loading={submitting} disabled={!title.trim()}>Lưu</Button>
             </>
           }>
      <form id={formId} onSubmit={onSubmit} className="flex flex-col gap-4">
        <Input label="Tên bài hát" value={title} onChange={(e) => setTitle(e.target.value)} maxLength={TITLE_MAX} required />
        <AlbumSelect value={albumId} onChange={setAlbumId} />
        <GenrePicker value={genreIds} onChange={setGenreIds} />
        <FeaturedPicker value={featured} onChange={setFeatured} />
        <FormError message={error} />
      </form>
    </Modal>
  );
}
