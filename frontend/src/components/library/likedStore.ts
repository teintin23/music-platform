"use client";
// Owner: [Hoàng Anh] — trạng thái "đã thích" dùng chung cho mọi LikeButton trên trang.
// Các nút cùng render trong một lượt được gom thành 1 request GET /api/library/liked/ids.

import { useEffect, useSyncExternalStore } from "react";
import { libraryService } from "@/services/library.service";

/** true / false = đã biết; không có key = chưa tải. */
const liked = new Map<number, boolean>();
const pending = new Set<number>();
const listeners = new Set<() => void>();
let scheduled = false;
let version = 0;
/** Cache thuộc về user nào; đổi tài khoản thì xoá. */
let owner: number | null = null;

function emit() {
  version++;
  listeners.forEach((l) => l());
}

function subscribe(l: () => void) {
  listeners.add(l);
  return () => listeners.delete(l);
}

function flush() {
  scheduled = false;
  const ids = [...pending];
  pending.clear();
  if (ids.length === 0) return;
  // URL query có giới hạn độ dài → chia lô 100 id
  for (let i = 0; i < ids.length; i += 100) {
    const batch = ids.slice(i, i + 100);
    libraryService.likedIds(batch).then(
      (yes) => {
        const set = new Set(yes);
        batch.forEach((id) => liked.set(id, set.has(id)));
        emit();
      },
      () => batch.forEach((id) => liked.delete(id)), // lỗi: để lần sau thử lại
    );
  }
}

function request(songId: number) {
  if (liked.has(songId) || pending.has(songId)) return;
  pending.add(songId);
  if (!scheduled) {
    scheduled = true;
    queueMicrotask(flush);
  }
}

function ensureOwner(userId: number) {
  if (owner === userId) return;
  owner = userId;
  liked.clear();
  pending.clear();
}

/** userId = null (khách) thì không gọi API và trả undefined. */
export function useLiked(songId: number, userId: number | null): boolean | undefined {
  useSyncExternalStore(subscribe, () => version, () => 0);
  useEffect(() => {
    if (userId === null) return;
    ensureOwner(userId);
    request(songId);
  }, [songId, userId]);
  return userId !== null && owner === userId ? liked.get(songId) : undefined;
}

export function setLiked(songId: number, value: boolean) {
  liked.set(songId, value);
  emit();
}
