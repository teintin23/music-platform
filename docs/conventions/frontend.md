# Frontend conventions (Next.js 16 · React 19 · TypeScript · Tailwind 4)

> **[SHARED]** Giao diện (màu, chữ, bố cục, component): **[`design-system.md`](design-system.md)** — đọc trước khi viết UI, xem mẫu ở `/ui-kit`.
>
> Agent: Next.js 16 khác dữ liệu huấn luyện. Trước khi dùng API của Next (routing, params, cache, proxy…) đọc `frontend/AGENTS.md` và `frontend/node_modules/next/dist/docs/`.

## 1. Chia lớp

```
app/<route>/page.tsx      # trang: ghép component, lấy params. Mỏng.
components/<domain>/      # UI + hook domain của owner
services/<domain>.service.ts  # gọi API, chỉ dùng http() từ services/http.ts
types/<domain>.ts         # interface đúng tên/field trong docs/api/*.md
```

Luồng dữ liệu: `page` → `component` → `service` → `http()` → backend. Component không `fetch` trực tiếp.

## 2. Mẫu code

### types — copy đúng từ docs/api

```ts
// types/library.ts — owner Hoàng Anh
import type { SongSummary } from "@/types/catalog";
import type { UserSummary } from "@/types/user";

export interface PlaylistSummary {
  id: number; name: string; isPublic: boolean; songCount: number;
  coverUrl: string | null; createdTime: string; owner: UserSummary;
}
```

### service

```ts
// services/library.service.ts — owner Hoàng Anh
import { http } from "@/services/http";
import type { CreatePlaylistRequest, PlaylistSummary } from "@/types/library";

export const libraryService = {
  myPlaylists: () => http<PlaylistSummary[]>("/library/playlists"),
  createPlaylist: (body: CreatePlaylistRequest) =>
    http<PlaylistSummary>("/library/playlists", { method: "POST", body: JSON.stringify(body) }),
  like: (songId: number) => http<void>(`/library/liked/${songId}`, { method: "PUT" }),
};
```

Upload multipart (Linh): `const fd = new FormData(); fd.append("file", file); fd.append("data", new Blob([JSON.stringify(data)], { type: "application/json" })); http("/studio/songs", { method: "POST", body: fd })`.

### page + component (client component cho dữ liệu cần đăng nhập)

```tsx
// app/(main)/library/page.tsx — owner Hoàng Anh
import { PlaylistGrid } from "@/components/library/PlaylistGrid";
export default function LibraryPage() {
  return <PlaylistGrid />;
}

// components/library/PlaylistGrid.tsx
"use client";
import { useEffect, useState } from "react";
import { libraryService } from "@/services/library.service";
import type { PlaylistSummary } from "@/types/library";

export function PlaylistGrid() {
  const [items, setItems] = useState<PlaylistSummary[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  useEffect(() => { libraryService.myPlaylists().then(setItems).catch((e) => setError(e.message)); }, []);
  if (error) return <p className="text-red-500">{error}</p>;
  if (!items) return <p className="opacity-60">Đang tải…</p>;
  if (items.length === 0) return <p className="opacity-60">Chưa có playlist nào</p>;
  return <div className="grid grid-cols-2 gap-4 md:grid-cols-4">{/* ... */}</div>;
}
```

Token lưu trong `localStorage` → dữ liệu theo user lấy ở client component. Trang public (home, artist, album, charts) cũng có thể lấy ở client cho đơn giản; tối ưu SSR là việc sau.

## 3. Quy tắc

- Mỗi màn hình có đủ 3 trạng thái: loading, error (hiện `HttpError.message`), empty.
- Tailwind utility class; màu/khoảng cách dùng giống `components/ui`. Không thêm thư viện UI/state/form khi chưa có PR `shared:` sửa `package.json`.
- Dùng component của người khác qua props trong `docs/api/README.md §4`; cần prop mới thì nhờ owner.
- Ảnh từ storage dùng `<img>` (URL presigned thay đổi) — không dùng `next/image` cho ảnh động.
- Không `console.log` khi commit. `npm run lint && npm run build` phải pass.
- File mới đặt đúng thư mục của mình; tên component PascalCase, hook `useXxx`, service `xxx.service.ts`.
