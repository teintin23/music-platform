"use client";
// Owner: [Hoàng Anh] — contract docs/api/README.md §4: { songId } — tự lấy/đổi trạng thái. US-08 · Rule 17.

import { useState } from "react";
import { Heart } from "lucide-react";
import { IconButton } from "@/components/ui/IconButton";
import { setLiked, useLiked } from "@/components/library/likedStore";
import { useLoginRedirect } from "@/components/library/useLoginRedirect";
import { useAuth } from "@/hooks/useAuth";
import { cn } from "@/lib/cn";
import { libraryService } from "@/services/library.service";

export interface LikeButtonProps {
  songId: number;
  /** Gọi sau khi like/unlike thành công (vd trang Liked Songs bỏ bài khỏi danh sách). */
  onChange?: (liked: boolean) => void;
}

export function LikeButton({ songId, onChange }: LikeButtonProps) {
  const { user } = useAuth();
  const liked = useLiked(songId, user?.id ?? null);
  const toLogin = useLoginRedirect();
  const [busy, setBusy] = useState(false);

  async function toggle() {
    if (!user) return toLogin();
    if (liked === undefined || busy) return;
    const next = !liked;
    setLiked(songId, next); // cập nhật ngay, lỗi thì trả lại
    setBusy(true);
    try {
      await (next ? libraryService.like(songId) : libraryService.unlike(songId));
      onChange?.(next);
    } catch {
      setLiked(songId, !next);
    } finally {
      setBusy(false);
    }
  }

  return (
    <IconButton aria-label={liked ? "Bỏ thích" : "Thích"} aria-pressed={liked ?? false} onClick={toggle}
                disabled={!!user && liked === undefined}>
      <Heart className={cn("h-4 w-4", liked && "fill-accent text-accent")} strokeWidth={1.75} />
    </IconButton>
  );
}
