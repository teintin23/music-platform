"use client";
// Owner: [Linh] — US-03: tạo artist profile từ tài khoản listener (Rule 1, 4).
import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Input } from "@/components/ui/Input";
import { errorMessage } from "@/components/catalog/errorMessage";
import { FormError } from "@/components/studio/FormError";
import { ARTIST_NAME_MAX } from "@/components/studio/limits";
import { useAuth } from "@/hooks/useAuth";
import { studioService } from "@/services/studio.service";

export function BecomeArtistForm() {
  const { refresh } = useAuth();
  const [name, setName] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await studioService.createProfile({ artistName: name.trim() });
      await refresh(); // artistId có giá trị → StudioGate mở workspace, không cần đăng nhập lại
    } catch (err) {
      setError(errorMessage(err));
      setSubmitting(false);
    }
  }

  return (
    <Card className="mx-auto w-full max-w-md p-6">
      <form onSubmit={onSubmit} className="flex flex-col gap-4">
        <div>
          <h1 className="text-xl font-semibold tracking-[-0.01em] text-ink">Trở thành artist</h1>
          <p className="mt-1 text-[13px] text-ink-soft">Đăng bài hát của bạn bằng chính tài khoản này. Bạn vẫn nghe nhạc như bình thường.</p>
        </div>
        <Input label="Nghệ danh" value={name} onChange={(e) => setName(e.target.value)} maxLength={ARTIST_NAME_MAX} required />
        <FormError message={error} />
        <Button type="submit" size="lg" loading={submitting} disabled={!name.trim()}>Tạo hồ sơ nghệ sĩ</Button>
      </form>
    </Card>
  );
}
