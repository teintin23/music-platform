# ADR 0003 — Xác thực bằng JWT stateless; trạng thái artist không nằm trong token

- **Trạng thái:** Accepted (Sprint 1, 13/12/2026; ghi thành văn bản 16/12/2026)
- **Liên quan:** FR-ACC-01, 02, 04, 07 · NFR-SEC-01..04 · Rule 1, 3, 19, 26 · task S1-HA-03, S1-HA-04

## Bối cảnh

Backend REST (Spring Boot) và frontend (Next.js) chạy ở hai cổng khác nhau. Cần xác thực đơn giản, không phải lưu session phía server, và ba module của ba người lấy user hiện tại theo cùng một cách. Listener có thể trở thành artist bất kỳ lúc nào (Rule 1, 4) mà không nên phải đăng nhập lại.

## Các phương án đã cân nhắc

| Phương án | Ưu | Nhược |
|---|---|---|
| Session cookie phía server | Thu hồi được ngay | Cần store session, CORS + cookie phức tạp hơn giữa 2 cổng |
| JWT tự viết (thư viện jjwt) | Quen thuộc | Thêm dependency, tự viết filter |
| **JWT HS256 qua `spring-boot-starter-oauth2-resource-server`** | Có sẵn trong Spring, filter và decoder chuẩn | Không thu hồi token trước hạn |

## Quyết định

- `JwtService` phát token HS256 bằng `NimbusJwtEncoder`; `SecurityConfig` giải mã bằng `NimbusJwtDecoder`, `SessionCreationPolicy.STATELESS`. Secret `app.jwt.secret` (≥ 32 byte, kiểm khi khởi động), hạn `app.jwt.expiration-minutes` (mặc định 1440).
- Claims: `sub` = userId, `username`, `role` (`listener` | `admin`). **Không** có claim artist: backend hỏi `CatalogQueryApi.isArtist(userId)` khi cần (`CurrentUserProvider.requireArtist()`).
- Module khác lấy user hiện tại **chỉ** qua `CurrentUserProvider` (security), không đọc `SecurityContextHolder`, không tự parse JWT.
- Quyền thô theo prefix URL (AGENTS.md §4) trong `SecurityConfig`; quyền chi tiết (chủ playlist, artist chỉ xem dữ liệu của mình) kiểm trong service.
- Frontend lưu token ở localStorage (gọi API) và cookie `mp_token` (SameSite=Lax) để `proxy.ts` chặn route khi chưa đăng nhập. Đăng xuất = client xoá cả hai.
- Mật khẩu hash BCrypt strength 10, tương thích hash `$2a$` trong seed (Rule 3).

## Hệ quả

- Tốt: không state phía server; tạo artist profile xong dùng được studio ngay; đổi username không làm token cũ hỏng (`sub` là id).
- Phải chấp nhận: token bị lộ dùng được tới khi hết hạn; logout chỉ là phía client. Chấp nhận được cho đồ án, ghi rõ là giới hạn.
- Việc phát sinh: mỗi request cần artist thì thêm một truy vấn `isArtist` (nhẹ, theo khoá chính).
