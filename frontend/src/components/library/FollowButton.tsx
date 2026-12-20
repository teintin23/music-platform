"use client";
// Owner: [Hoàng Anh] — contract docs/api/README.md §4: { artistId, initialCount? }. US-09 · Rule 18.
// Có initialCount thì nút hiện kèm số người theo dõi và cập nhật ngay khi bấm (US-09-AC1, AC3).

import { useEffect, useState } from "react";
import { UserRoundCheck, UserRoundPlus } from "lucide-react";
import { Button } from "@/components/ui/Button";
import { useLoginRedirect } from "@/components/library/useLoginRedirect";
import { useAuth } from "@/hooks/useAuth";
import { libraryService } from "@/services/library.service";
import type { FollowState } from "@/types/library";

export interface FollowButtonProps {
  artistId: number;
  initialCount?: number;
  /** Gọi sau mỗi lần đổi trạng thái, kèm số follower mới. */
  onChange?: (state: FollowState) => void;
}

export function FollowButton({ artistId, initialCount, onChange }: FollowButtonProps) {
  const { user, loading } = useAuth();
  const toLogin = useLoginRedirect();
  const [state, setState] = useState<FollowState | null>(null);
  const [busy, setBusy] = useState(false);

  // Tải trạng thái thật (public: khách nhận following = false). Đợi useAuth để gửi kèm token.
  useEffect(() => {
    if (loading) return;
    let alive = true;
    libraryService.followState(artistId).then((s) => alive && setState(s), () => {});
    return () => { alive = false; };
  }, [artistId, loading, user?.id]);

  async function toggle() {
    if (!user) return toLogin();
    if (!state || busy) return;
    setBusy(true);
    try {
      const next = await (state.following ? libraryService.unfollow(artistId) : libraryService.follow(artistId));
      setState(next);
      onChange?.(next);
    } catch {
      // giữ nguyên trạng thái cũ
    } finally {
      setBusy(false);
    }
  }

  const following = state?.following ?? false;
  const count = state?.followerCount ?? initialCount;
  const Icon = following ? UserRoundCheck : UserRoundPlus;

  return (
    <Button variant={following ? "secondary" : "primary"} onClick={toggle} loading={busy}
            disabled={!!user && state === null} aria-pressed={following}>
      {!busy && <Icon aria-hidden className="h-4 w-4" strokeWidth={1.75} />}
      {following ? "Đang theo dõi" : "Theo dõi"}
      {initialCount !== undefined && count !== undefined && (
        <span className="text-[13px] font-normal opacity-80 tabular-nums">· {count.toLocaleString("vi-VN")}</span>
      )}
    </Button>
  );
}
