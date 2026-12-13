# API — auth

Owner: **[Hoàng Anh]** · package `com.musicplatform.auth` (+ `security`) · Spec 2.1, 4.1 · Rules 1, 2, 3

```ts
interface RegisterRequest { username: string; email: string; password: string } // username 3-50 [a-zA-Z0-9_.], email hợp lệ <=100, password >= 8
interface LoginRequest    { usernameOrEmail: string; password: string }
interface AuthResponse    { token: string; expiresAt: string; user: MeResponse }   // MeResponse: xem user.md
```

| Method | Path | Quyền | Request | Response | Lỗi | Rule |
|---|---|---|---|---|---|---|
| POST | `/api/auth/register` | public | `RegisterRequest` | 201 `AuthResponse` (role luôn `listener`) | 400, 409 `USERNAME_TAKEN` / `EMAIL_TAKEN` | 2, 3 |
| POST | `/api/auth/login` | public | `LoginRequest` | 200 `AuthResponse` | 401 `BAD_CREDENTIALS` | 3 |
| POST | `/api/auth/logout` | đăng nhập | — | 204 (JWT stateless: client xoá token) | | |

Mật khẩu lưu BCrypt (`BCryptPasswordEncoder`, strength 10) — tương thích hash `$2a$` trong seed.
