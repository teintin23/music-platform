# API — user

Owner: **[Hoàng Anh]** · package `com.musicplatform.user` · Spec 4.1 · Rules 1, 2, 3

```ts
interface MeResponse {
  id: number; username: string; email: string;
  role: "listener" | "admin";
  artistId: number | null;     // = id nếu đã có artist profile (lấy qua CatalogQueryApi.isArtist)
  createdTime: string;
}
interface UpdateMeRequest       { username?: string; email?: string }
interface ChangePasswordRequest { currentPassword: string; newPassword: string }
```

| Method | Path | Quyền | Request | Response | Lỗi | Rule |
|---|---|---|---|---|---|---|
| GET | `/api/users/me` | đăng nhập | — | `MeResponse` | 401 | |
| PATCH | `/api/users/me` | đăng nhập | `UpdateMeRequest` | `MeResponse` (token cũ vẫn hợp lệ vì JWT `sub` là id) | 409 `USERNAME_TAKEN` / `EMAIL_TAKEN` | 2 |
| PUT | `/api/users/me/password` | đăng nhập | `ChangePasswordRequest` | 204 | 401 `BAD_CREDENTIALS` | 3 |

Tạo artist profile **không** nằm ở đây: `POST /api/studio/profile` (Linh, catalog.md) vì bảng `artist` thuộc catalog.

Java: `user.api.UserQueryApi` — xem `docs/api/README.md §3`.
