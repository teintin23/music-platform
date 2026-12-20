"use client";
// Owner: [Linh] — US-04: upload bài 15–30 giây. Sai thời lượng hoặc thiếu thể loại thì không gửi request (AC8).
import { useRef, useState } from "react";
import { Upload } from "lucide-react";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Input } from "@/components/ui/Input";
import { errorMessage } from "@/components/catalog/errorMessage";
import { AlbumSelect } from "@/components/studio/AlbumSelect";
import { FeaturedPicker, type FeaturedArtist } from "@/components/studio/FeaturedPicker";
import { FileField } from "@/components/studio/FileField";
import { FormError } from "@/components/studio/FormError";
import { GenrePicker } from "@/components/studio/GenrePicker";
import {
  COVER_MAX_BYTES, IMAGE_ACCEPT, TITLE_MAX, checkAudio, checkDuration, checkImage, measureDuration,
} from "@/components/studio/limits";
import { studioService } from "@/services/studio.service";

interface AudioPick {
  file: File;
  /** null khi đang đo hoặc file không hợp lệ */
  durationSec: number | null;
  error: string | null;
}

export function SongUploadForm({ onUploaded }: { onUploaded: () => void }) {
  const [title, setTitle] = useState("");
  const [audio, setAudio] = useState<AudioPick | null>(null);
  const [cover, setCover] = useState<File | null>(null);
  const [genreIds, setGenreIds] = useState<number[]>([]);
  const [albumId, setAlbumId] = useState<number | null>(null);
  const [featured, setFeatured] = useState<FeaturedArtist[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const latestFile = useRef<File | null>(null);
  const coverError = cover && checkImage(cover, COVER_MAX_BYTES);

  async function pickAudio(file: File | null) {
    latestFile.current = file;
    setError(null);
    if (!file) {
      setAudio(null);
      return;
    }
    const invalid = checkAudio(file);
    setAudio({ file, durationSec: null, error: invalid });
    if (invalid) return;
    if (!title.trim()) setTitle(file.name.replace(/\.mp3$/i, "").slice(0, TITLE_MAX));
    let result: AudioPick;
    try {
      const durationSec = await measureDuration(file);
      result = { file, durationSec, error: checkDuration(durationSec) };
    } catch (err) {
      result = { file, durationSec: null, error: errorMessage(err) };
    }
    if (latestFile.current === file) setAudio(result); // người dùng có thể đã chọn file khác
  }

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!audio) return setError("Hãy chọn file nhạc.");
    if (audio.error) return setError(audio.error);
    if (audio.durationSec === null) return setError("Đang đọc file nhạc, hãy đợi một chút.");
    if (genreIds.length === 0) return setError("Hãy chọn ít nhất một thể loại.");
    if (coverError) return setError(coverError);
    setError(null);
    setSubmitting(true);
    try {
      await studioService.uploadSong(
        { title: title.trim(), durationSec: audio.durationSec, genreIds, albumId, featuredArtistIds: featured.map((a) => a.id) },
        audio.file,
        cover,
      );
      onUploaded();
    } catch (err) {
      setError(errorMessage(err));
      setSubmitting(false);
    }
  }

  return (
    <Card className="p-6">
      <form onSubmit={onSubmit} className="flex flex-col gap-4">
        <h2 className="text-lg font-semibold tracking-[-0.01em] text-ink">Đăng bài hát mới</h2>
        <div className="grid gap-4 md:grid-cols-2">
          <FileField label="File nhạc" accept="audio/mpeg" error={audio?.error}
                     hint={audio?.durationSec != null ? `Thời lượng: ${audio.durationSec} giây` : "MP3, 15–30 giây, tối đa 10 MB"}
                     onSelect={pickAudio} />
          <FileField label="Ảnh bìa (không bắt buộc)" accept={IMAGE_ACCEPT} error={coverError}
                     hint="Không có thì dùng ảnh của album" onSelect={setCover} />
          <Input label="Tên bài hát" value={title} onChange={(e) => setTitle(e.target.value)} maxLength={TITLE_MAX} required />
          <AlbumSelect value={albumId} onChange={setAlbumId} />
        </div>
        <GenrePicker value={genreIds} onChange={setGenreIds} />
        <FeaturedPicker value={featured} onChange={setFeatured} />
        <FormError message={error} />
        <div>
          <Button type="submit" loading={submitting}>
            {!submitting && <Upload aria-hidden className="h-4 w-4" strokeWidth={1.75} />} Đăng bài
          </Button>
        </div>
      </form>
    </Card>
  );
}
