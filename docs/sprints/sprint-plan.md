# Sprint plan — 14/12 → 19/12/2026 (nộp trước 20/12)

> **[SHARED]** Agent: tìm task theo ID (vd `S1-HA-03`), đọc đúng các file trong **Input**, chỉ tạo/sửa file trong **Output**, xong khi đạt mọi **AC**.
> Cập nhật trạng thái task ở bảng §6 trong cùng PR (đánh dấu `[x]`).
> **Story** trỏ tới [`docs/spec/user-stories.md`](../spec/user-stories.md): tiêu chí chấp nhận nghiệp vụ `US-xx-ACn` nằm ở đó; **AC** của task bên dưới là phần kỹ thuật bổ sung. Task xong khi đạt cả hai. Yêu cầu gốc có mã: [`docs/spec/srs.md`](../spec/srs.md). Quy trình: [`docs/process/quy-trinh-du-an.md`](../process/quy-trinh-du-an.md).

## 1. Lịch tổng thể

| Sprint | Ngày | Mục tiêu (demo được cuối sprint) |
|---|---|---|
| S0 ✅ | CN 13/12 | Monorepo, docker-compose, schema + trigger, AGENTS.md, CODEOWNERS (commit `3534d0a`) |
| **S1 — Walking skeleton** | T2 14 – T3 15/12 | Đăng ký/đăng nhập → tạo artist profile → upload bài → bài hiện ở "Newest releases" → bấm phát → play được ghi vào DB |
| **S2 — Feature complete** | T4 16 – T5 17/12 | Playlist/like/follow, search & browse, trang artist/album, quản lý studio, admin kiểm duyệt, charts chạy 00:00, thống kê listener |
| **S3 — Analytics & release** | T6 18 – T7 19/12 | Artist analytics, admin dashboard, 177 bài demo thật, bug bash, **code freeze T7 18:00**, tập demo |
| Buffer | CN 20/12 | Chỉ sửa lỗi chặn demo, nộp bài |

### Nhịp làm việc mỗi ngày

| Giờ | Việc |
|---|---|
| 09:00 (15') | Sync: hôm qua merge gì, hôm nay task nào, đang bị chặn bởi ai |
| cả ngày | Mỗi người ≥ 1 PR merge/ngày, PR < ~400 dòng. Review PR của người khác trong ≤ 2 giờ |
| 21:00 | **Integration check** trên `main`: `git pull` → `docker compose down -v && docker compose up -d` → chạy backend + frontend → đi qua checklist §5. Lỗi thuộc vùng ai người đó sửa đầu giờ sáng |

### Cổng phụ thuộc (critical path)

| Mốc | Phải merge | Ai đang chờ |
|---|---|---|
| **T2 14/12 12:00** | 3 PR contract `S1-*-01` + `S1-HA-02` (common) | Tất cả. Sau mốc này code song song dựa trên interface/types, mock phần chưa có |
| T2 14/12 21:00 | `S1-HA-03` security/auth, `S1-L-02` catalog read | Mọi endpoint cần đăng nhập; `CatalogQueryApi` thật |
| T3 15/12 18:00 | `S1-L-04` upload, `S1-TA-02` playback, `S1-HA-05` layout | Demo S1 |
| T5 17/12 12:00 | `S2-L-04` CatalogModerationApi | Admin backend của Hoàng Anh (trước đó dùng mock) |
| T6 18/12 12:00 | `S3-HA-01` seed 177 bài + `S3-TA-02` seed plays | Chart/analytics có dữ liệu để demo |

Trước khi phụ thuộc merge: dùng `@MockitoBean` cho interface `api/` trong test, và FE dùng dữ liệu giả trong component (xoá trước khi merge).

## 2. Cách giao task cho AI agent (prompt mẫu)

```text
Bạn là agent của <Hoàng Anh|Linh|Tuấn Anh>. Làm task <ID> trong docs/sprints/sprint-plan.md.
1. Đọc AGENTS.md, docs/README.md, rồi toàn bộ file trong mục Input của task.
   Task có giao diện: đọc thêm docs/conventions/design-system.md và dùng components/ui (mẫu ở /ui-kit).
2. git switch main && git pull --rebase && git switch -c <branch của task>
3. Chỉ tạo/sửa file trong mục Output. Cần sửa file ngoài vùng → dừng và báo tôi.
4. Viết test cho các Rule trong task. Chạy ./mvnw test và/hoặc npm run lint && npm run build.
5. Commit theo đúng message của task (có thể chia nhiều commit cùng scope), push, tạo PR theo template.
```

Nhiều agent trên cùng máy: mỗi task một worktree — `git worktree add ../mp-<id> -b <branch>`.

---

## 3. Sprint 1 — Walking skeleton (T2 14 – T3 15/12)

### S1-HA-01 · Contract identity & library (T2 sáng)
- **Input:** `docs/api/README.md`, `auth.md`, `user.md`, `library.md`, `admin.md`; `docs/conventions/backend.md` §1–2
- **Output:**
  - `backend/.../security/CurrentUser.java`, `security/CurrentUserProvider.java` (interface)
  - `backend/.../user/api/UserQueryApi.java`, `user/api/dto/UserSummary.java`
  - `backend/.../library/api/FollowQueryApi.java`
  - `frontend/src/types/{auth,user,library,admin}.ts`
- **AC:** chỉ có interface/record/type, không logic; tên field khớp docs từng ký tự; `./mvnw -q compile` và `npm run build` pass; doc được sửa (nếu có) nằm trong cùng PR
- **Branch:** `hoanganh/docs/contracts-identity` · **Commit:** `docs(api): freeze identity and library contracts`

### S1-HA-02 · Common foundation `[SHARED]` (T2 sáng)
- **Input:** `docs/api/README.md` §1–2 (ErrorResponse, PageResponse, ErrorCode), `docs/conventions/backend.md`
- **Output:** `backend/.../common/exception/{ApiException,ErrorCode,GlobalExceptionHandler}.java`, `common/dto/{ErrorResponse,PageResponse}.java` (+ `PageResponse.from(Page<T>)`), `common/config/{CorsConfig,OpenApiConfig,JpaConfig}.java`
- **AC:** `ErrorCode` có đủ mã trong README §2 kèm `HttpStatus`; lỗi `@Valid` → 400 `VALIDATION_FAILED` với message nêu field; exception lạ → 500 `INTERNAL_ERROR` không lộ stacktrace; CORS cho `app.cors.allowed-origins`; Swagger mở ở `/swagger-ui.html` có nút Authorize Bearer; unit test cho handler
- **Branch:** `hoanganh/chore/common-foundation` · **PR title:** `shared: common exception, dto, config` · **Commit:** `chore(common): add error handling, page dto, cors and openapi config`

### S1-L-01 · Contract catalog (T2 sáng)
- **Input:** `docs/api/README.md` §2–4, `catalog.md`, `search.md`, `storage.md`
- **Output:** `backend/.../catalog/api/{CatalogQueryApi,CatalogModerationApi}.java`, `catalog/api/dto/{SongSummary,ArtistSummary,ArtistCredit,AlbumRef,AlbumSummary,GenreDto,AdminSongRow,AdminAlbumRow,AdminArtistRow,GenreAdminRow}.java`, `storage/service/FileStorage.java` (interface); `frontend/src/types/catalog.ts`; `frontend/src/components/catalog/{SongRow,SongCard,AlbumCard,ArtistCard}.tsx` (props đúng contract, UI tối giản)
- **AC:** như S1-HA-01; `SongRow` nhận `actions` và gọi `usePlayer().play(song, queue)` (dùng stub của S1-TA-01, nếu chưa merge thì tạm `onClick` rỗng + TODO)
- **Branch:** `linh/docs/contracts-catalog` · **Commit:** `docs(api): freeze catalog contracts and shared catalog components`

### S1-TA-01 · Contract playback, chart, stats + Player API (T2 sáng)
- **Input:** `docs/api/README.md` §3–4, `playback.md`, `chart.md`, `stats.md`
- **Output:** `backend/.../playback/api/PlaybackQueryApi.java`; `frontend/src/types/{playback,chart,stats}.ts`; `frontend/src/providers/PlayerProvider.tsx` (context, state, hàm rỗng), `frontend/src/hooks/usePlayer.ts`; `frontend/src/providers/index.tsx` `[SHARED]` gộp `AuthProvider` (stub) + `PlayerProvider`; sửa `frontend/src/app/layout.tsx` `[SHARED]` bọc `<Providers>`
- **AC:** gọi `usePlayer()` ngoài provider ném lỗi rõ ràng; build pass; PR nêu rõ 2 file SHARED được sửa
- **Branch:** `tuananh/docs/contracts-playback` · **Commit:** `docs(api): freeze playback, chart and stats contracts with player hook`

### S1-HA-03 · Security, JWT, auth & user API
- **Story:** US-01 Đăng ký / đăng nhập / đăng xuất; US-02 Quản lý tài khoản (API) (spec 2.1, 4.1) · Rules 2, 3
- **Input:** `docs/api/auth.md`, `user.md`, README §1 (JWT claims), `docs/conventions/backend.md` §3–4, `database/init.sql` (bảng `app_user`), `database/seed/10_users.sql`
- **Output:** `security/{SecurityConfig,JwtService,JwtAuthConverter,CurrentUserProviderImpl,PasswordConfig}.java`; `user/entity/AppUser.java`, `user/repository/AppUserRepository.java`, `user/service/{UserService,UserQueryService}.java`, `user/controller/UserController.java`, `user/dto/*`; `auth/controller/AuthController.java`, `auth/service/AuthService.java`, `auth/dto/*`; test `backend/src/test/java/com/musicplatform/{auth,user}/**`
- **AC:**
  - JWT HS256 bằng `spring-boot-starter-oauth2-resource-server` (`NimbusJwtEncoder/Decoder`), secret `app.jwt.secret`, hạn `app.jwt.expiration-minutes`; claims đúng README §1
  - `SecurityConfig` áp đúng bảng prefix ở AGENTS.md §4 (public/đăng nhập/admin); 401/403 trả `ErrorResponse` JSON
  - `requireArtist()` gọi `CatalogQueryApi.isArtist` (mock trong test nếu S1-L-02 chưa merge)
  - Đăng nhập được bằng `admin`/`mai` + `password123` từ seed; trùng username/email → 409 (Rule 2); DB chỉ có hash (Rule 3)
  - Test: register OK, trùng username 409, login sai 401, `/api/users/me` không token 401, đổi mật khẩu sai current 401
- **Branch:** `hoanganh/feat/auth-jwt` · **Commit:** `feat(auth): JWT register/login and user profile API (Rules 2, 3)`
- **Phụ thuộc:** S1-HA-01, S1-HA-02

### S1-HA-04 · Auth frontend + route guard
- **Story:** US-01 (UI)
- **Input:** `docs/api/auth.md`, `user.md`, README §4 (`useAuth`), `docs/conventions/frontend.md`, `frontend/AGENTS.md` (phần proxy)
- **Output:** `frontend/src/app/(auth)/{layout.tsx,login/page.tsx,register/page.tsx}`; `components/auth/{LoginForm,RegisterForm}.tsx`; `services/{auth,user}.service.ts`; `providers/AuthProvider.tsx` (thay stub); `hooks/useAuth.ts`; `src/proxy.ts`
- **AC:** đăng ký → tự đăng nhập → về `/`; lỗi 409/401 hiện dưới form; token lưu localStorage **và** cookie `mp_token` (SameSite=Lax) để `proxy.ts` chặn `/library/*`, `/account`, `/studio/*`, `/admin/*` khi chưa đăng nhập (`/playlists/*` để mở vì playlist public xem được khi chưa đăng nhập — Rule 15) (redirect `/login?next=...`); `useAuth().user` có `role`, `artistId`; logout xoá cả hai
- **Branch:** `hoanganh/feat/auth-ui` · **Commit:** `feat(auth-ui): login, register pages and route guard`
- **Phụ thuộc:** S1-HA-03 (có thể làm song song, gọi API thật khi merge)

### S1-HA-05 · UI kit + app shell `[SHARED]`
- **Input:** `docs/conventions/frontend.md`, `docs/api/README.md` §4, AGENTS.md §3 (route của từng người)
- **Output:** `components/ui/{Button,Input,Card,Modal,Spinner,EmptyState,Tabs}.tsx`; `components/layout/{Sidebar,Header,UserMenu}.tsx`; `app/(main)/layout.tsx`; `app/globals.css` (theme tối)
- **AC:** Sidebar có link: Home, Search, Charts, Library, Liked, Following, Stats; mục Studio hiện khi đã đăng nhập và không phải admin (listener chưa là artist vào `/studio` để "Trở thành artist" — S1-L-05), Admin khi `role = admin`; Header có ô tìm kiếm submit sang `/search?q=`; slot `PlayerBar` (import `components/player/PlayerBar` — nếu chưa có thì placeholder); responsive ≥ 375px; build pass
- **Branch:** `hoanganh/feat/app-shell` · **PR title:** `shared: ui kit and app shell` · **Commit:** `feat(ui): add ui kit, sidebar, header and main layout`

### S1-L-02 · Catalog entities + public read API
- **Story:** US-05 Xem bài mới phát hành / theo genre (spec 2.3, 4.4) · Rules 6, 10, 28
- **Input:** `docs/api/catalog.md` (bảng Public), README §2–3, `database/init.sql` (artist, album, song, genre, song_artist, song_genre), `docs/conventions/backend.md`
- **Output:** `catalog/entity/{Artist,Album,Song,Genre,SongArtist,SongGenre}.java`, `catalog/repository/*`, `catalog/service/{CatalogQueryService,SongMapper}.java` (implements `CatalogQueryApi`), `catalog/controller/CatalogController.java`; test `catalog/**`
- **AC:** đủ 7 endpoint public; mọi query bỏ song bị gỡ, song thuộc album bị gỡ, song có main artist bị gỡ; `artists` trong `SongSummary` main đứng đầu; `audioUrl`/`coverUrl` lấy từ `FileStorage.presignedGetUrl` (mock được); `findSongs` 1 query cho cả danh sách (không N+1); test: song bị gỡ → 404 và không có trong newest
- **Branch:** `linh/feat/catalog-read-api` · **Commit:** `feat(catalog): entities and public catalog read API (Rules 6, 10, 28)`
- **Phụ thuộc:** S1-L-01, S1-HA-02

### S1-L-03 · Storage (S3 / RustFS)
- **Input:** `docs/api/storage.md`, `backend/src/main/resources/application.yml` (`app.storage.*`), `docker-compose.yml` (service `storage`)
- **Output:** `storage/config/StorageConfig.java` (bean `MinioClient`, `@ConfigurationProperties`), `storage/service/S3FileStorage.java` (implements `FileStorage`); test `storage/**`
- **AC:** khởi động backend tạo bucket `music` nếu chưa có; `put` trả key dạng `songs/<uuid>.mp3`; presigned URL mở được trên trình duyệt trong 1 giờ; lỗi storage → `ApiException(STORAGE_ERROR)`
- **Branch:** `linh/feat/storage-s3` · **Commit:** `feat(storage): S3 file storage with presigned URLs`

### S1-L-04 · Artist profile + upload bài hát
- **Story:** US-03 Trở thành artist; US-04 Upload single (spec 2.1, 2.2, 4.3) · Rules 1, 4, 5, 6, 7, 8, 9, 10
- **Input:** `docs/api/catalog.md` (bảng Studio + đoạn "Upload là 1 transaction"), `docs/spec/business-rules.md`, `docs/api/README.md` §3 (`CurrentUserProvider.requireArtist`)
- **Output:** `catalog/controller/StudioController.java`, `catalog/service/{StudioService,ArtistProfileService}.java`, `catalog/dto/{CreateArtistProfileRequest,SongUploadData,UpdateSongRequest,...}.java`; test `catalog/**`
- **AC:**
  - `POST /api/studio/profile`: listener → 201; lần 2 → 409 `ALREADY_ARTIST`; admin → 403 (Rule 1, 4)
  - `POST /api/studio/songs` multipart: chỉ `audio/mpeg` ≤ 10MB; `durationSec` ngoài 15–30 → 400; `genreIds` rỗng → 400 `GENRE_REQUIRED`; người upload là `main`, `featuredArtistIds` là `featured`; `albumId` của người khác → 403
  - Lỗi sau khi đã upload file → object bị xoá; bài mới xuất hiện đầu `GET /api/catalog/songs/newest`
  - Test cho từng rule 1, 4, 5, 7, 9
- **Branch:** `linh/feat/studio-upload` · **Commit:** `feat(catalog): artist profile and song upload (Rules 1, 4-10)`
- **Phụ thuộc:** S1-L-02, S1-L-03, S1-HA-03

### S1-L-05 · Home + Studio upload UI
- **Story:** US-03, US-04, US-05 (UI)
- **Input:** `docs/api/catalog.md`, README §4, `docs/conventions/frontend.md`
- **Output:** `app/(main)/page.tsx`; `components/catalog/{NewestReleases,GenreChips}.tsx`; `app/studio/{layout.tsx,page.tsx,songs/page.tsx}`; `components/studio/{BecomeArtistForm,SongUploadForm,StudioSongTable}.tsx`; `services/{catalog,studio}.service.ts`
- **AC:** home hiện 20 bài mới nhất + danh sách genre; bấm bài thì phát (qua `SongRow`); `/studio` khi chưa là artist hiện form "Trở thành artist", xong thì `useAuth().refresh()`; form upload đo duration bằng `new Audio(URL.createObjectURL(file))`, chặn trước khi gửi nếu ngoài 15–30s, chọn ≥ 1 genre, tìm featured artist; upload xong bài hiện trong bảng studio
- **Branch:** `linh/feat/home-studio-ui` · **Commit:** `feat(catalog-ui): home newest releases and studio upload`

### S1-TA-02 · Ghi lượt nghe
- **Story:** US-06 Phát nhạc & ghi play (spec 2.4) · Rules 12, 13, 14, 27
- **Input:** `docs/api/playback.md`, README §3 (`CatalogQueryApi.findDurationSec`), `database/init.sql` (bảng `play`, trigger `play_within_duration`)
- **Output:** `playback/entity/Play.java`, `playback/repository/PlayRepository.java`, `playback/service/{PlaybackService,PlaybackQueryService}.java`, `playback/controller/PlayController.java`, `playback/dto/*`; test `playback/**`
- **AC:** 201 với `isStream = secondListened >= 15`; `secondListened` > duration hoặc > 30 hoặc < 0 → 400 `INVALID_PLAY` (kiểm ở service, không đợi trigger); song bị gỡ → 404; cùng user nghe 1 bài nhiều lần → nhiều record (Rule 14); `countStreams` đúng với dữ liệu test
- **Branch:** `tuananh/feat/record-play` · **Commit:** `feat(playback): record plays and stream counting (Rules 12-14)`
- **Phụ thuộc:** S1-TA-01, S1-HA-03

### S1-TA-03 · Player
- **Story:** US-06 (UI): play, pause, resume, next trong queue
- **Input:** `docs/api/playback.md` (đoạn "Khi nào FE gọi"), README §4 (`usePlayer`)
- **Output:** `providers/PlayerProvider.tsx` (thật), `components/player/{PlayerBar,ProgressBar,QueueButton}.tsx`, `services/playback.service.ts`
- **AC:** một `HTMLAudioElement` duy nhất cho cả app; play/pause/resume/next; tự next khi hết bài; đếm `secondListened` bằng thời gian thực phát (pause không đếm); gọi `POST /api/plays` đúng 1 lần mỗi lần dừng (hết bài, next, chọn bài khác, `pagehide` với `keepalive`) — không gọi khi pause; chưa đăng nhập bấm play → chuyển `/login`; PlayerBar hiện cover, tên bài, artist, tiến độ
- **Branch:** `tuananh/feat/player` · **Commit:** `feat(player): global audio player with play reporting (Rule 12)`
- **Phụ thuộc:** S1-TA-01; tích hợp thật khi S1-TA-02 merge

**Demo S1 (T3 15/12 21:00):** đăng ký `test1` → `/studio` trở thành artist → upload 1 mp3 30s (genre Pop) → home thấy bài → phát hết → `SELECT * FROM play` có 1 dòng `second_listened = 30`.

---

## 4. Sprint 2 — Feature complete (T4 16 – T5 17/12)

### S2-HA-01 · Library API
- **Story:** US-07 Playlist; US-08 Liked songs; US-09 Follow (spec 2.5, 2.6, 4.5) · Rules 15, 16, 17, 18
- **Input:** `docs/api/library.md`, README §3, `database/init.sql` (playlist, playlist_song — constraint `uq_playlist_position` DEFERRABLE, liked_song, follow)
- **Output:** `library/entity/{Playlist,PlaylistSong,LikedSong,Follow}.java`, `library/repository/*`, `library/service/{PlaylistService,LikeService,FollowService,FollowQueryService}.java`, `library/controller/{PlaylistController,LikeController,FollowController}.java`, `library/dto/*`; test `library/**`
- **AC:** đủ 17 endpoint; private playlist của người khác → 404; thêm trùng → 409 (Rule 16); xoá bài thì position dồn 1..n; reorder 1 transaction, sai tập id → 400; like/unlike, follow/unfollow idempotent; `FollowState.followerCount` đổi ngay (spec 2.6); song bị gỡ không xuất hiện trong playlist/liked; test cho Rule 15, 16, 17, 18
- **Branch:** `hoanganh/feat/library-api` · **Commit:** `feat(library): playlists, liked songs and follows API (Rules 15-18)`

### S2-HA-02 · Library UI + nút dùng chung
- **Story:** US-07, US-08, US-09 (UI)
- **Input:** `docs/api/library.md`, README §4 (LikeButton, AddToPlaylistButton, FollowButton, SongRow)
- **Output:** `app/(main)/library/{page.tsx,liked/page.tsx,following/page.tsx}`, `app/(main)/playlists/[playlistId]/page.tsx`; `components/library/{PlaylistGrid,CreatePlaylistModal,PlaylistHeader,PlaylistSongList,LikeButton,AddToPlaylistButton,FollowButton}.tsx`; `services/library.service.ts`
- **AC:** tạo/đổi tên/xoá/đổi public-private; thêm bài từ mọi `SongRow` qua `AddToPlaylistButton`; đổi thứ tự bằng nút lên/xuống (gửi `PUT order`); Liked Songs tách khỏi playlist, phát được cả list; Following list; `FollowButton` cập nhật số follower ngay; playlist public của người khác xem được, không có nút sửa
- **Branch:** `hoanganh/feat/library-ui` · **Commit:** `feat(library-ui): playlists, liked songs, following and action buttons`

### S2-HA-03 · Admin moderation API
- **Story:** US-12 Admin kiểm duyệt catalogue (spec 2.9, 4.2) · Rules 11, 28
- **Input:** `docs/api/admin.md`, README §3 (`CatalogModerationApi`)
- **Output:** `admin/controller/{AdminCatalogController,AdminGenreController}.java`, `admin/dto/*`; test `admin/**` (mock `CatalogModerationApi`)
- **AC:** đủ endpoint trong admin.md; mọi endpoint 403 với non-admin; `remove` truyền `adminId` từ `CurrentUserProvider`; lỗi 409 từ catalog được trả nguyên
- **Branch:** `hoanganh/feat/admin-moderation-api` · **Commit:** `feat(admin): catalog moderation and genre management API (Rules 11, 28)`
- **Phụ thuộc:** S2-L-04 (dùng mock trước 17/12 12:00)

### S2-HA-04 · Admin UI + Account UI
- **Story:** US-12 (UI); US-02 Quản lý tài khoản (UI)
- **Input:** `docs/api/admin.md`, `user.md`, `catalog.md` (`POST /api/studio/profile`)
- **Output:** `app/admin/{layout.tsx,page.tsx,catalog/page.tsx,genres/page.tsx}`; `components/admin/{CatalogTable,RemoveDialog,EditSongDialog,GenreManager}.tsx`; `services/admin.service.ts`; `app/(main)/account/page.tsx`; `components/auth/{AccountForm,ChangePasswordForm}.tsx`
- **AC:** `/admin/*` chỉ admin (khác → redirect `/`); tab Songs/Albums/Artists có tìm kiếm, lọc removed, gỡ/khôi phục (hiện ai gỡ, lúc nào), sửa tên/genre; quản lý genre, xoá genre đang dùng hiện lỗi 409; trang account đổi username/email/password, nút "Trở thành artist" gọi `studioService.createProfile` của Linh
- **Branch:** `hoanganh/feat/admin-account-ui` · **Commit:** `feat(admin-ui): moderation, genre management and account settings`

### S2-L-01 · Trang artist, album, genre
- **Story:** US-10 Duyệt theo artist/album/genre (spec 2.3, 2.6, 4.4)
- **Input:** `docs/api/catalog.md`, README §3 (`FollowQueryApi`), §4 (`FollowButton`)
- **Output:** backend: bổ sung `catalog/service/*`, `catalog/controller/CatalogController.java` (artist detail có `followerCount`, `appearsOn`); frontend: `app/(main)/artists/{page.tsx,[artistId]/page.tsx}`, `app/(main)/albums/[albumId]/page.tsx`, `app/(main)/genres/[genreId]/page.tsx`, `components/catalog/{ArtistHeader,AlbumHeader,TrackList}.tsx`
- **AC:** trang artist: avatar, tên, số follower + `FollowButton`, albums, singles, appears on; trang album: track list phát được cả album làm queue; trang genre: phân trang; artist/album bị gỡ → trang 404
- **Branch:** `linh/feat/artist-album-pages` · **Commit:** `feat(catalog): artist, album and genre pages`

### S2-L-02 · Search
- **Story:** US-11 Tìm kiếm (spec 2.3)
- **Input:** `docs/api/search.md`
- **Output:** `search/controller/SearchController.java`, `search/service/SearchService.java`, `search/dto/SearchResponse.java`; `app/(main)/search/page.tsx`, `components/search/{SearchResults,SearchBox}.tsx`, `services/search.service.ts`; test `search/**`
- **AC:** "late bus" tìm thấy "Late Bus" (không phân biệt hoa thường); trả 3 nhóm; bỏ item bị gỡ; trang search đọc `?q=` từ URL, debounce 300ms, có empty state
- **Branch:** `linh/feat/search` · **Commit:** `feat(search): keyword search across songs, artists and albums`

### S2-L-03 · Quản lý studio
- **Story:** US-13 Artist quản lý bài/album (spec 4.3)
- **Input:** `docs/api/catalog.md` (Studio), README §3 (`PlaybackQueryApi`)
- **Output:** backend `catalog/service/StudioService.java`, `StudioController.java` (albums, PATCH song/album/profile, `streamCount`); frontend `app/studio/albums/page.tsx`, `components/studio/{AlbumForm,EditSongDialog,ProfileForm}.tsx`
- **AC:** tạo/sửa album (có cover); sửa title/genre/album/featured của bài mình là main; danh sách bài kèm `streamCount` lấy từ `PlaybackQueryApi` (1 lần gọi cho cả list); featured artist không sửa được bài
- **Branch:** `linh/feat/studio-manage` · **Commit:** `feat(catalog): studio album and song management with stream counts`

### S2-L-04 · CatalogModerationApi (phục vụ admin)
- **Story:** US-12 (phần dữ liệu) · Rules 5, 11, 28
- **Input:** README §3 (`CatalogModerationApi`), `docs/api/admin.md`, `database/init.sql` (trigger `*_removed_by_is_admin`)
- **Output:** `catalog/service/CatalogModerationService.java`; test `catalog/**`
- **AC:** list có `q`, lọc `removed`; remove ghi `removed_by`/`removed_time`, restore xoá cả hai; xoá genre đang dùng → `ApiException(GENRE_IN_USE)`; trùng tên → `GENRE_NAME_TAKEN`; sửa genre của bài với list rỗng → `GENRE_REQUIRED`
- **Branch:** `linh/feat/catalog-moderation` · **Commit:** `feat(catalog): moderation API for admin (Rules 5, 11, 28)`
- **Hạn:** T5 17/12 12:00

### S2-TA-01 · Chart job
- **Story:** US-14 Chart hằng ngày (spec 2.7) · Rules 21, 22, 23, 24, 27
- **Input:** `docs/api/chart.md` (mục Thuật toán), `docs/spec/business-rules.md`, `database/init.sql` (chart, chart_song, chart_artist, chart_listener, index `idx_play_*`)
- **Output:** `chart/entity/{Chart,ChartSong,ChartArtist,ChartListener}.java`, `chart/repository/ChartQueryRepository.java` (native SQL), `chart/service/ChartBuilder.java`, `chart/scheduler/ChartScheduler.java`; test `chart/**`
- **AC:** cron `app.chart.cron` + zone `app.chart.zone`; khởi động thì build nếu hôm nay chưa có; 9 chart / 1 transaction; test với dữ liệu tự tạo chứng minh: collab tính cho cả 2 artist (22), hoà stream thì nhiều distinct listener thắng rồi reached_time sớm hơn (23), `previous_rank` đúng / null khi mới (24), play < 15s không tính (13)
- **Branch:** `tuananh/feat/daily-chart-job` · **Commit:** `feat(chart): daily top-10 chart generation (Rules 21-24)`

### S2-TA-02 · Charts API + UI
- **Story:** US-14 (UI) (spec 4.6)
- **Input:** `docs/api/chart.md`, README §4 (`ChartTable`)
- **Output:** `chart/controller/ChartController.java`, `chart/service/ChartQueryService.java`, `chart/dto/*`; `app/(main)/charts/page.tsx`, `components/charts/{ChartTable,MovementBadge,ChartTabs}.tsx`, `services/chart.service.ts`
- **AC:** 3 tab type × 3 kỳ; mỗi dòng hiện rank, badge ▲/▼/–/NEW, số stream; song chart phát được; hiện "Cập nhật lúc …"; chưa có chart → empty state
- **Branch:** `tuananh/feat/charts-ui` · **Commit:** `feat(chart-ui): charts page with movement badges (Rule 24)`

### S2-TA-03 · Thống kê listener
- **Story:** US-15 Thống kê cá nhân (spec 2.8, 4.7) · Rules 13, 26
- **Input:** `docs/api/stats.md` (3 endpoint `/api/stats/me/*`)
- **Output:** `stats/repository/ListenerStatsRepository.java`, `stats/service/ListenerStatsService.java`, `stats/controller/ListenerStatsController.java`, `stats/dto/*`; `app/(main)/stats/page.tsx`, `components/stats/{StatCard,TopList,ListeningTimeChart,HistoryTable}.tsx`, `services/stats.service.ts`; test `stats/**`
- **AC:** history gồm cả play < 15s, lọc ngày; top songs/artists/genres theo kỳ; listening time theo ngày/tuần/tháng (biểu đồ cột bằng div + Tailwind, không thêm thư viện); hiện rank listener chart nếu có; chỉ thấy dữ liệu của mình
- **Branch:** `tuananh/feat/listener-stats` · **Commit:** `feat(stats): listener history, top lists and listening time (Rules 13, 26)`

**Demo S2 (T5 17/12 21:00):** listener tìm "levitating" → thêm vào playlist mới → like → follow artist (số follower +1) → admin gỡ bài → bài biến mất khỏi search/playlist → restart backend → `/charts` có dữ liệu → `/stats` hiện lịch sử.

---

## 5. Sprint 3 — Analytics & release (T6 18 – T7 19/12)

### S3-HA-01 · Dữ liệu demo thật (177 bài Deezer)
- **Input:** `deezer_data/SeedGenerator.java`, `deezer_data/json/` (local, gitignore — lấy từ Drive nhóm), `uploads/songs/*.mp3`, `database/init.sql`, `database/seed.sql`
- **Output:** `tools/seed/SeedGenerator.java` (port từ bản cũ: cột `role` thay `is_admin`, mật khẩu `password123`, `file_url = songs/<trackId>.mp3`, không TRUNCATE); sinh `database/seed/10_users.sql`, `database/seed/20_catalog.sql`; `docker-compose.yml` `[SHARED]`: service `seed-media` (profile `seed`, image `amazon/aws-cli`, `s3 sync ./uploads/songs s3://music/songs`); README mục "Nạp dữ liệu demo"
- **AC:** `docker compose down -v && docker compose up -d && docker compose --profile seed run --rm seed-media` → 177 bài hiện ở home và phát được; giữ tài khoản `admin`, `mai`, `tung`, `minh`; seed chạy không lỗi trigger (song + credit + genre trong cùng BEGIN/COMMIT)
- **Branch:** `hoanganh/chore/demo-seed` · **PR title:** `shared: demo dataset and seed-media service` · **Commit:** `chore(seed): generate demo catalog from Deezer dataset`
- **Hạn:** T6 18/12 12:00 · Ghi chú: Linh review `20_catalog.sql` (dữ liệu catalog)

### S3-HA-02 · Admin dashboard UI + seed library
- **Story:** US-17 (UI) · Rules 20, 26
- **Input:** `docs/api/stats.md` (mục `/api/admin/stats/*`), README §4 (`StatCard`, `ChartTable` của Tuấn Anh)
- **Output:** `app/admin/dashboard/page.tsx`, `components/admin/{PlatformTotals,StreamsPerDayChart,ArtistFollowerTable}.tsx`; `database/seed/30_library.sql` (playlist, liked, follow cho tài khoản demo)
- **AC:** dashboard hiện tổng số bài/user/artist/stream hôm nay, stream theo ngày 30 ngày, cả 3 chart, bảng follower mọi artist (bấm xem danh sách follower) — Rule 20, 26
- **Branch:** `hoanganh/feat/admin-dashboard-ui` · **Commit:** `feat(admin-ui): platform dashboard`
- **Phụ thuộc:** S3-TA-02 (API), S2-TA-02 (`ChartTable`)

### S3-L-01 · Polish catalog & studio
- **Input:** checklist §7, issue từ integration check
- **Output:** file trong vùng Linh: avatar/cover upload (`PATCH /api/studio/profile`), skeleton loading, ảnh fallback, responsive các trang catalog/studio
- **AC:** không còn TODO/mock; mọi trang của Linh có loading/error/empty; Lighthouse accessibility ≥ 80 trên home
- **Branch:** `linh/fix/catalog-polish` · **Commit:** `fix(catalog-ui): loading states, image fallbacks and responsive layout`

### S3-L-02 · Test & sửa lỗi catalog
- **Input:** `docs/spec/business-rules.md` (Rules 1, 4–11, 28)
- **Output:** `backend/src/test/java/com/musicplatform/{catalog,search,storage}/**` + fix trong vùng Linh
- **AC:** mỗi rule của Linh có ≥ 1 test pass; không N+1 trên newest/artist detail (log SQL ≤ 5 query/request)
- **Branch:** `linh/test/catalog-rules` · **Commit:** `test(catalog): cover business rules 1, 4-11, 28`

### S3-TA-01 · Artist analytics
- **Story:** US-16 Artist analytics (spec 2.8, 4.8) · Rules 19, 22, 25, 26, 27
- **Input:** `docs/api/stats.md` (mục `/api/stats/artist/*`)
- **Output:** `stats/repository/ArtistStatsRepository.java`, `stats/service/ArtistStatsService.java`, `stats/controller/ArtistStatsController.java`; `app/studio/analytics/page.tsx`, `components/stats/{ArtistOverviewCards,SongStatsTable,StreamsByHourChart,FollowerList}.tsx`; test `stats/**`
- **AC:** artistId luôn lấy từ token (không nhận từ query) — Rule 19; monthly listeners = distinct listener có stream 30 ngày (25); stream bài collab tính cho mình (22); new followers 7/30 ngày; streams theo giờ đủ 24 cột; vị trí trên chart hiện tại
- **Branch:** `tuananh/feat/artist-analytics` · **Commit:** `feat(stats): artist analytics dashboard (Rules 19, 22, 25)`

### S3-TA-02 · Admin stats API + seed plays
- **Story:** US-17 Admin dashboard (spec 4.9) · Rules 20, 26
- **Input:** `docs/api/stats.md` (mục `/api/admin/stats/*`), `database/seed/40_plays.sql`
- **Output:** `stats/repository/AdminStatsRepository.java`, `stats/service/AdminStatsService.java`, `stats/controller/AdminStatsController.java`; `database/seed/40_plays.sql` (≈ 20.000 play trong 60 ngày bằng `generate_series`, ~70% ≥ 15s, phân bố lệch để chart có thứ hạng rõ)
- **AC:** 4 endpoint admin stats đúng contract; `streams-per-day` đủ mọi ngày; sau seed + restart backend, cả 9 chart có 10 entry
- **Branch:** `tuananh/feat/admin-stats` · **Commit:** `feat(stats): admin platform stats and demo play history (Rules 20, 26)`
- **Hạn:** T6 18/12 12:00 (API) — Hoàng Anh làm UI

### S3-ALL · Bug bash, code freeze, demo (T7 19/12)
- **Input:** checklist §7, `docs/sprints/demo-script.md` (Hoàng Anh viết sáng T7)
- **Output:** fix trong vùng của mình; mỗi người 1 PR `fix(<module>): ...`
- **AC:** 10:00–12:00 mỗi người test vùng của người khác theo checklist, mở issue (gán owner); 18:00 **code freeze** — sau đó chỉ merge fix lỗi chặn demo, có 2 approve; 20:00 tập demo 15 phút trên máy sạch (`git clone` → làm theo README)

---

## 6. Bảng theo dõi

| ID | Owner | Sprint | Trạng thái |
|---|---|---|---|
| S1-HA-01 · S1-HA-02 · S1-HA-03 · S1-HA-04 · S1-HA-05 | Hoàng Anh | S1 | [x] [x] [x] [x] [x] |
| S1-L-01 · S1-L-02 · S1-L-03 · S1-L-04 · S1-L-05 | Linh | S1 | [ ] [ ] [ ] [ ] [ ] |
| S1-TA-01 · S1-TA-02 · S1-TA-03 | Tuấn Anh | S1 | [ ] [ ] [ ] |
| S2-HA-01 · S2-HA-02 · S2-HA-03 · S2-HA-04 | Hoàng Anh | S2 | [ ] [ ] [ ] [ ] |
| S2-L-01 · S2-L-02 · S2-L-03 · S2-L-04 | Linh | S2 | [ ] [ ] [ ] [ ] |
| S2-TA-01 · S2-TA-02 · S2-TA-03 | Tuấn Anh | S2 | [ ] [ ] [ ] |
| S3-HA-01 · S3-HA-02 | Hoàng Anh | S3 | [ ] [ ] |
| S3-L-01 · S3-L-02 | Linh | S3 | [ ] [ ] |
| S3-TA-01 · S3-TA-02 | Tuấn Anh | S3 | [ ] [ ] |
| S3-ALL | cả nhóm | S3 | [ ] |

## 7. Checklist integration (chạy mỗi tối 21:00 và trước demo)

- [ ] `docker compose down -v && docker compose up -d` không lỗi; `./mvnw test` pass; `npm run lint && npm run build` pass
- [ ] Đăng ký, đăng nhập, đăng xuất; vào `/library` khi chưa login bị chuyển `/login`
- [ ] Listener trở thành artist, upload bài 15–30s; file 40s bị từ chối; không chọn genre bị từ chối
- [ ] Home "Newest releases" có bài vừa upload; search tìm thấy song/artist/album
- [ ] Phát, pause, resume, next; hết bài tự chuyển; mỗi lần dừng đúng 1 dòng `play`
- [ ] Playlist: tạo, thêm, xoá, đổi thứ tự, public/private; thêm trùng báo lỗi
- [ ] Like/unlike; follow/unfollow cập nhật số follower ngay
- [ ] Admin gỡ bài → biến mất ở home/search/playlist; khôi phục → hiện lại; xoá genre đang dùng bị chặn
- [ ] Charts 3 loại × 3 kỳ có badge up/down/new; thời gian cập nhật đúng
- [ ] Stats listener, analytics artist (chỉ của mình), dashboard admin hiển thị số liệu
