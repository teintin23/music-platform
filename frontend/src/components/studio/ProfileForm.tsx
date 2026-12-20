"use client";
// Owner: [Linh] — US-13-AC6: đổi nghệ danh, avatar (≤ 2 MB).
import Link from "next/link";
import { useState } from "react";
import { Artwork } from "@/components/ui/Artwork";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Input } from "@/components/ui/Input";
import { errorMessage } from "@/components/catalog/errorMessage";
import { QueryView } from "@/components/catalog/QueryView";
import { FileField } from "@/components/studio/FileField";
import { FormError } from "@/components/studio/FormError";
import { ARTIST_NAME_MAX, AVATAR_MAX_BYTES, IMAGE_ACCEPT, checkImage } from "@/components/studio/limits";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { studioService } from "@/services/studio.service";
import type { ArtistSummary } from "@/types/catalog";

export function ProfileForm() {
  const query = useCatalogQuery("my-profile", studioService.profile);
  return (
    <QueryView query={query} loading={<div className="h-64 max-w-xl animate-pulse rounded-xl bg-surface" />}>
      {(profile) => <Form initial={profile} />}
    </QueryView>
  );
}

function Form({ initial }: { initial: ArtistSummary }) {
  const [profile, setProfile] = useState(initial);
  const [name, setName] = useState(initial.name);
  const [avatar, setAvatar] = useState<File | null>(null);
  const [fileKey, setFileKey] = useState(0);
  const [error, setError] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const avatarError = avatar && checkImage(avatar, AVATAR_MAX_BYTES);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setSaved(false);
    setSubmitting(true);
    try {
      setProfile(await studioService.updateProfile({ artistName: name.trim(), avatar }));
      setAvatar(null);
      setFileKey((k) => k + 1); // ô chọn file trở về trống
      setSaved(true);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Card className="max-w-xl p-6">
      <form onSubmit={onSubmit} className="flex flex-col gap-4">
        <div className="flex items-center gap-4">
          <Artwork src={profile.avatarUrl} alt={profile.name} seed={profile.name} shape="circle" className="w-20 shrink-0" />
          <div className="min-w-0">
            <h1 className="truncate text-xl font-semibold tracking-[-0.01em] text-ink">{profile.name}</h1>
            <Link href={`/artists/${profile.id}`} className="text-[13px] font-medium text-indigo-300 transition-colors duration-200 hover:text-indigo-200">
              Xem trang nghệ sĩ
            </Link>
          </div>
        </div>
        <Input label="Nghệ danh" value={name} onChange={(e) => setName(e.target.value)} maxLength={ARTIST_NAME_MAX} required />
        <FileField key={fileKey} label="Ảnh đại diện" accept={IMAGE_ACCEPT} hint="JPEG, PNG, WebP hoặc GIF, tối đa 2 MB"
                   error={avatarError} onSelect={setAvatar} />
        <FormError message={error} />
        <div className="flex items-center gap-3">
          <Button type="submit" loading={submitting} disabled={!name.trim() || !!avatarError}>Lưu thay đổi</Button>
          {saved && <span role="status" className="text-[13px] text-ink-soft">Đã lưu</span>}
        </div>
      </form>
    </Card>
  );
}
