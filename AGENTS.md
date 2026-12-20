# AGENTS.md — Music Streaming Platform (Group 5)

> File này dành cho **mọi AI coding agent** (Claude Code, Codex, Cursor, Copilot, Gemini…) và cho người.
> Đọc hết §1–§5 trước khi sửa bất kỳ file nào. `CLAUDE.md` chỉ import file này.
> **[SHARED]** — chỉ sửa qua PR có review của cả 3 người.

## 1. Dự án

Tên sản phẩm: **Muzique**. Web nghe nhạc 3 vai trò: **Listener** (tìm, nghe, playlist, follow), **Artist** (đăng bài 15–30s, xem analytics), **Admin** (kiểm duyệt catalogue, dashboard).
Đặc tả nghiệp vụ, 28 business rules, EERD và schema: [`docs/Project Proposal - Group 5.pdf`](docs/Project%20Proposal%20-%20Group%205.pdf). Yêu cầu có mã (FR-xxx-nn, NFR) ở [`docs/spec/srs.md`](docs/spec/srs.md); tiêu chí chấp nhận (US-xx-ACn) ở [`docs/spec/user-stories.md`](docs/spec/user-stories.md). Khi code một tính năng, **trích Rule số mấy và ID tiêu chí** trong test/PR.

**Tài liệu cho agent:** [`docs/README.md`](docs/README.md) (thứ tự đọc) · [`docs/sprints/sprint-plan.md`](docs/sprints/sprint-plan.md) (task theo ID) · [`docs/process/sdd-protocol.md`](docs/process/sdd-protocol.md) (các bước làm một task) · [`docs/api/`](docs/api/README.md) (contract) · [`docs/spec/`](docs/spec/srs.md) (SRS, rule, user story) · [`docs/conventions/`](docs/conventions/backend.md) · **giao diện: [`docs/conventions/design-system.md`](docs/conventions/design-system.md)** · quy trình nhóm: [`docs/process/quy-trinh-du-an.md`](docs/process/quy-trinh-du-an.md).

| Phần | Công nghệ | Thư mục |
|---|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Spring Security (JWT), Maven wrapper | `backend/` |
| Frontend | Next.js 16 (App Router), React 19, TypeScript, Tailwind CSS 4 | `frontend/` |
| Database | PostgreSQL 17 — schema ở `database/init.sql`, Hibernate chỉ `validate` | `database/` |
| Hạ tầng dev | Docker Compose: PostgreSQL + pgAdmin + RustFS (S3, thay MinIO) | `docker-compose.yml` |

### Lệnh chạy

```bash
docker compose up -d                         # Postgres :5433, pgAdmin :5050, S3 :9000 (console :9001)
docker compose down -v && docker compose up -d   # reset DB (chạy lại init.sql + seed.sql)

cd backend  && ./mvnw spring-boot:run        # API :8080, Swagger: /swagger-ui.html   (Windows: mvnw.cmd)
cd backend  && ./mvnw test                   # cần docker compose đang chạy

cd frontend && npm install && npm run dev    # Web :3000
cd frontend && npm run lint && npm run build
```

Tài khoản seed (mật khẩu `password123`): `admin` (admin), `mai`, `tung` (listener + artist), `minh` (listener).

## 2. Luật vàng cho AI agent (bắt buộc)

1. **Biết mình đang làm cho ai.** Hỏi/đọc nhánh hiện tại (`hoanganh/…`, `linh/…`, `tuananh/…`) để biết owner. Chỉ tạo/sửa file thuộc vùng của owner đó (bảng §3).
2. **Không sửa file của người khác.** Cần thay đổi ở vùng khác → dừng lại, ghi rõ yêu cầu (file, lý do, đề xuất) vào mô tả PR hoặc báo người dùng. Được phép **đọc** và **import** code public của module khác.
3. **File `[SHARED]` không sửa trực tiếp trong PR tính năng.** Tách thành PR riêng, nhỏ, tiêu đề bắt đầu `shared:`, cần review của cả 2 người còn lại.
4. **Không tự ý**: thêm dependency (`pom.xml`, `package.json` là SHARED), đổi schema (`init.sql`), đổi cấu hình (`application.yml`, `docker-compose.yml`, `next.config.ts`, `tsconfig.json`), format lại / đổi tên hàng loạt file, chạy `git push --force`.
5. **Không đổi line ending / format file không liên quan.** `.editorconfig` + `.gitattributes` đã chuẩn hoá LF, 4 space cho Java/SQL, 2 space cho TS.
6. **Trước khi báo xong**: backend `./mvnw test` pass; frontend `npm run lint && npm run build` pass; không còn file tạm, log, `.env`.
7. Không commit secret, file `.mp3`, `uploads/`, `deezer_data/`.
8. **Mọi giao diện theo [`docs/conventions/design-system.md`](docs/conventions/design-system.md)**: đọc trước khi viết UI; dùng token màu (`bg-surface`, `text-ink-soft`…) và component trong `components/ui` (xem mẫu ở `/ui-kit`); không tự chế màu, font, icon, nền sáng.
9. **Làm theo đặc tả ([`docs/process/sdd-protocol.md`](docs/process/sdd-protocol.md))** cho mọi thay đổi hành vi, sửa lỗi, refactor: trước khi code, xác định tiêu chí chấp nhận (dùng ID `US-xx-ACn` có sẵn, thiếu thì đề xuất thêm); rule thiếu hoặc mâu thuẫn → hỏi, không tự đoán; khi báo xong, ghi mỗi tiêu chí PASS / FAIL / UNVERIFIED kèm bằng chứng.

## 3. Bản đồ sở hữu (Ownership map)

**Phân chia theo chiều dọc (vertical slice)**: mỗi người sở hữu trọn một nhóm tính năng từ DB-access → API → UI, nên gần như không bao giờ cùng sửa một file.

| Owner | Phạm vi (mục trong đặc tả) | Backend packages | Frontend |
|---|---|---|---|
| **Hoàng Anh** | Tài khoản & phân quyền (4.1), Kiểm duyệt catalogue (4.2), Thư viện cá nhân: playlist, liked songs, follow (4.5), UI admin dashboard (4.9), UI kit + app shell, dữ liệu demo | `security`, `auth`, `user`, `library`, `admin` · `tools/seed` | `(auth)/*`, `(main)/account`, `(main)/library/*`, `(main)/playlists/*`, `admin/*` (cả `admin/dashboard`), `components/ui`, `components/layout` (bản đầu) |
| **Linh** | Artist workspace: upload, album, sửa bài (4.3), Khám phá: search, browse, trang artist/album (4.4), lưu file nhạc | `catalog`, `storage`, `search` | `(main)/page.tsx` (home), `(main)/search`, `(main)/genres/*`, `(main)/artists/*`, `(main)/albums/*`, `studio/*` (trừ `studio/analytics`) |
| **Tuấn Anh** | Phát nhạc & ghi lượt nghe (4.4, Rule 12–14), Charts (4.6, Rule 21–24), Thống kê listener (4.7), Artist analytics (4.8), API admin stats (4.9) | `playback`, `chart`, `stats` | `(main)/charts`, `(main)/stats`, `studio/analytics`, player bar, `components/{charts,stats}` (Hoàng Anh dùng lại cho admin dashboard) |

### Cây thư mục với nhãn sở hữu

```text
music-platform/
├── AGENTS.md                         [SHARED - Chỉ sửa qua PR có review]  luật cho AI agent (file này)
├── CLAUDE.md                         [SHARED]  import AGENTS.md cho Claude Code
├── README.md                         [SHARED]
├── setup.sh                          [SHARED]  dựng skeleton thư mục (Sprint 0)
├── docker-compose.yml                [SHARED]  postgres + pgadmin + rustfs (S3)
├── .env.example                      [SHARED]  .env thật bị gitignore
├── .gitignore  .gitattributes  .editorconfig   [SHARED]
├── .github/
│   ├── CODEOWNERS                    [SHARED]  ép review đúng owner
│   ├── ISSUE_TEMPLATE/bug.md         [SHARED]  issue chỉ dùng cho lỗi
│   ├── workflows/ci.yml              [SHARED]  CI: ./mvnw test + npm lint/build cho mọi PR
│   └── pull_request_template.md      [SHARED]
├── docker/pgadmin/servers.json       [SHARED]
│
├── docs/
│   ├── README.md                     [SHARED]  chỉ mục + thứ tự đọc cho agent
│   ├── Project Proposal - Group 5.pdf, ERD.drawio, ERD.png   [SHARED]
│   ├── spec/srs.md                   [SHARED]  SRS: FR/NFR có mã, use case, ma trận phân quyền
│   ├── spec/business-rules.md        [SHARED]  28 rule dạng text
│   ├── spec/user-stories.md          [SHARED]  user story + tiêu chí chấp nhận US-xx-ACn
│   ├── process/                      [SHARED]  quy-trinh-du-an.md (quy trình nhóm), sdd-protocol.md (bước làm task cho agent)
│   ├── conventions/backend.md, frontend.md   [SHARED]  code mẫu
│   ├── conventions/design-system.md  [SHARED]  design system Muzique — bắt buộc cho mọi UI
│   ├── design/muzique-reference.png  [SHARED]  ảnh giao diện tham chiếu
│   ├── adr/                          [SHARED]  quyết định kiến trúc (NNNN-tieu-de.md, mẫu 0000-template.md)
│   ├── sprints/sprint-plan.md        [SHARED]  task S1–S3 · demo-script.md [Hoàng Anh]
│   └── api/                          contract API — README.md [SHARED] (kiểu dùng chung, interface gọi chéo)
│       ├── auth.md  user.md  library.md  admin.md        [Hoàng Anh]
│       ├── catalog.md  search.md  storage.md             [Linh]
│       └── playback.md  chart.md  stats.md               [Tuấn Anh]
│
├── database/
│   ├── init.sql                      [SHARED - review cả 3]  toàn bộ schema + trigger
│   ├── seed.sql                      [SHARED]  chỉ chứa các dòng \ir, không INSERT
│   └── seed/
│       ├── 10_users.sql              [Hoàng Anh]
│       ├── 20_catalog.sql            [Hoàng Anh]  sinh bởi tools/seed (Linh review)
│       ├── 30_library.sql            [Hoàng Anh]
│       └── 40_plays.sql              [Tuấn Anh]
├── tools/seed/                       [Hoàng Anh]  SeedGenerator: deezer_data → seed SQL
│
├── backend/                          Spring Boot — package gốc com.musicplatform
│   ├── pom.xml  mvnw  mvnw.cmd  .mvn/   [SHARED]
│   └── src/
│       ├── main/resources/application.yml   [SHARED]  (application-local.yml: cá nhân, gitignore)
│       ├── main/java/com/musicplatform/
│       │   ├── MusicPlatformApplication.java [SHARED]
│       │   ├── common/               [SHARED]  config/ (CORS, OpenAPI) · exception/ (GlobalExceptionHandler, ErrorCode)
│       │   │                                   dto/ (PageResponse, ErrorResponse) · util/
│       │   ├── security/             [Hoàng Anh]  SecurityConfig, JWT filter, CurrentUser
│       │   ├── auth/                 [Hoàng Anh]  register / login / logout
│       │   ├── user/                 [Hoàng Anh]  app_user, đổi username/email/password (tạo artist profile: catalog `/api/studio/profile`)
│       │   ├── library/              [Hoàng Anh]  playlist, playlist_song, liked_song, follow
│       │   ├── admin/                [Hoàng Anh]  gỡ/sửa song-album-artist (gọi catalog.api), quản lý genre
│       │   ├── catalog/              [Linh]       artist, album, song, genre, song_artist, song_genre + studio API
│       │   ├── storage/              [Linh]       S3 client, tạo bucket, upload/presigned URL
│       │   ├── search/               [Linh]       tìm song/artist/album, browse
│       │   ├── playback/             [Tuấn Anh]   ghi play (Rule 12–14)
│       │   ├── chart/                [Tuấn Anh]   chart, chart_song/artist/listener, scheduler 00:00
│       │   └── stats/                [Tuấn Anh]   listener stats, artist analytics, platform totals
│       └── test/java/com/musicplatform/<module>/   [owner của module]
│
└── frontend/                         Next.js App Router
    ├── package.json  package-lock.json  tsconfig.json  next.config.ts  eslint.config.mjs   [SHARED]
    ├── AGENTS.md                     [SHARED]  do Next.js sinh — đọc docs trong node_modules/next/dist/docs/
    ├── public/                       [SHARED]  (ảnh riêng: public/<domain>/…)
    └── src/
        ├── app/
        │   ├── layout.tsx  globals.css  favicon.ico   [SHARED]
        │   ├── (auth)/login, register                 [Hoàng Anh]
        │   ├── (main)/layout.tsx                       [SHARED]  shell: sidebar + player bar
        │   ├── (main)/page.tsx                         [Linh]    home: newest releases, browse
        │   ├── (main)/search, genres/[genreId], artists/[artistId], albums/[albumId]   [Linh]
        │   ├── (main)/account, library/{liked,following}, playlists/[playlistId]       [Hoàng Anh]
        │   ├── (main)/charts, stats                    [Tuấn Anh]
        │   ├── studio/layout.tsx, songs, albums        [Linh]
        │   ├── studio/analytics                        [Tuấn Anh]
        │   └── admin/layout.tsx, catalog, genres, dashboard   [Hoàng Anh]  (dashboard gọi API stats của Tuấn Anh)
        ├── components/
        │   ├── ui/  layout/                            [SHARED]  Button, Card, MediaCard, Pill… · AppShell, Sidebar, Header (bản đầu: Hoàng Anh)
        │   ├── auth/  library/  admin/                 [Hoàng Anh]
        │   ├── catalog/  search/  studio/              [Linh]     SongRow, AlbumCard, ArtistCard…
        │   └── player/  charts/  stats/                [Tuấn Anh] PlayerBar, ChartTable, StatCard…
        ├── services/   http.ts [SHARED] · auth|user|library|admin.service.ts [Hoàng Anh]
        │               catalog|search|studio.service.ts [Linh] · playback|chart|stats.service.ts [Tuấn Anh]
        ├── types/      common.ts [SHARED] · auth|user|library|admin.ts [Hoàng Anh]
        │               catalog.ts [Linh] · playback|chart|stats.ts [Tuấn Anh]
        ├── hooks/      useAuth.ts [Hoàng Anh] · useCatalog*.ts [Linh] · usePlayer.ts [Tuấn Anh]
        ├── providers/  AuthProvider.tsx [Hoàng Anh] · PlayerProvider.tsx [Tuấn Anh] · index.tsx [SHARED]
        ├── lib/                                         [SHARED]  cn(), formatDuration()…
        └── proxy.ts                                     [Hoàng Anh]  chặn route theo role (Next 16: middleware → proxy)
```

Thư mục `services/`, `types/`, `hooks/`, `providers/` dùng chung nhưng **owner tính theo tên file**: chỉ tạo/sửa file mang tên domain của mình.

## 4. Ranh giới module (để không phải sửa code của nhau)

### Backend

- Mỗi module có cấu trúc: `controller/ service/ repository/ entity/ dto/` (+ `api/` nếu module khác cần gọi).
- **Gọi chéo module chỉ qua package `api/`** của module đó: interface + DTO bất biến (Java `record`). Không import `entity/`, `repository/`, `service/` của module khác.
  - `catalog.api` [Linh]: `CatalogQueryApi` (song/album/artist summary, duration, kiểm tra tồn tại), `CatalogModerationApi` (admin gỡ/sửa — Linh implement, Hoàng Anh gọi).
  - `user.api` [Hoàng Anh]: `UserQueryApi` (username theo id).
  - `library.api` [Hoàng Anh]: `FollowQueryApi` (số follower, đang follow?) cho trang artist của Linh.
  - `playback.api` [Tuấn Anh]: số stream của song (cho trang studio của Linh).
  - Chữ ký đầy đủ: [`docs/api/README.md` §3](docs/api/README.md).
- **Entity tham chiếu entity của module khác bằng ID** (`Integer songId`), không dùng `@ManyToOne` xuyên module.
- Ngoại lệ đã thống nhất: `chart` và `stats` [Tuấn Anh] được **đọc** mọi bảng bằng native SQL (thống kê), tuyệt đối không ghi vào bảng của module khác.
- Người dùng hiện tại: inject `CurrentUserProvider` từ `security` [Hoàng Anh], không tự parse JWT.
- Lỗi: ném `ApiException(ErrorCode.X)` từ `common.exception`; không tự viết `@ControllerAdvice` riêng.
- Soft delete: “gỡ” = set `removed_by` + `removed_time` (Rule 28). Query cho listener luôn lọc `removed_time IS NULL`.

### Quy ước URL (mỗi owner một prefix → SecurityConfig ít khi phải sửa)

| Prefix | Owner | Quyền |
|---|---|---|
| `/api/auth/**` | Hoàng Anh | public |
| `/api/users/me/**`, `/api/library/**` | Hoàng Anh | đã đăng nhập |
| `/api/admin/catalog/**`, `/api/admin/genres/**` | Hoàng Anh | admin |
| `/api/catalog/**`, `/api/search/**` | Linh | public (GET) |
| `/api/studio/**` | Linh | artist |
| `/api/plays/**`, `/api/stats/me/**` | Tuấn Anh | đã đăng nhập |
| `/api/charts/**` | Tuấn Anh | public (GET) |
| `/api/stats/artist/**` | Tuấn Anh | artist (chỉ dữ liệu của mình, Rule 19, 26) |
| `/api/admin/stats/**` | Tuấn Anh | admin |

JSON camelCase; ngày giờ ISO-8601; phân trang `?page=0&size=20` → `PageResponse<T>`; lỗi → `ErrorResponse { status, code, message, timestamp }`.

### Frontend

- Gọi API **chỉ qua** `services/<domain>.service.ts` dùng `http()` trong `services/http.ts`; không `fetch` trực tiếp trong component.
- Được import component của người khác (vd `components/catalog/SongRow`, `hooks/usePlayer`) nhưng **không sửa**; cần prop mới → nhờ owner.
- Phát nhạc ở bất kỳ trang nào: `usePlayer().play(song, queue)` từ `PlayerProvider` [Tuấn Anh].
- Giao diện: theo `docs/conventions/design-system.md` — token màu trong `globals.css`, component `components/ui` (mẫu: `/ui-kit`), icon `lucide-react` (stroke 1.75).
- Tailwind utility class; không thêm thư viện UI/CSS khác khi chưa có PR `shared:`.
- Next.js 16 khác dữ liệu huấn luyện của AI: đọc `frontend/AGENTS.md` và `frontend/node_modules/next/dist/docs/` trước khi dùng API Next.

## 5. File [SHARED] và quy trình sửa

| File/thư mục | Người soạn bản đầu (Sprint 0) |
|---|---|
| `backend/.../common/**`, `CurrentUserProvider`, `components/ui/**`, `components/layout/**`, `(main)/layout.tsx` | Hoàng Anh (S1-HA-02, S1-HA-05) |
| `catalog.api` interfaces + DTO, `components/catalog/SongRow` | Linh (S1-L-01) |
| `PlayerProvider`/`usePlayer` API, `providers/index.tsx`, bọc provider trong `app/layout.tsx` | Tuấn Anh (S1-TA-01) |
| `docs/api/README.md`, `docs/spec`, `docs/conventions`, `docs/sprints/sprint-plan.md` | cả nhóm |
| `init.sql`, `pom.xml`, `package.json`, `application.yml`, `docker-compose.yml` | cả nhóm, qua PR `shared:` |

Quy trình: PR riêng tiêu đề `shared: …` → mô tả lý do + ảnh hưởng → 2 approve → merge sớm → mọi người `git pull --rebase` ngay.
Đổi `init.sql`: ghi rõ lệnh reset DB trong PR; mọi người chạy `docker compose down -v && docker compose up -d` sau khi pull.

## 6. Git workflow

- `main` luôn build được, được bảo vệ: chỉ merge qua PR, không push trực tiếp (trừ commit Sprint 0).
- Nhánh: `<owner>/<type>/<mô-tả>` — owner ∈ `hoanganh | linh | tuananh`, type ∈ `feat | fix | refactor | test | docs | chore`. Ví dụ `linh/feat/upload-song`, `tuananh/feat/daily-chart-job`.
- Commit: Conventional Commits có scope là module: `feat(catalog): upload song with genres (Rule 5)`.
- PR nhỏ (< ~400 dòng), mỗi ngày `git pull --rebase origin main` ít nhất một lần.
- AI agent chạy song song trên cùng máy: dùng `git worktree` riêng cho mỗi nhánh.

## 7. Definition of Done

- [ ] Chỉ thay đổi file thuộc vùng của owner (hoặc PR `shared:` riêng).
- [ ] Contract trong `docs/api/<domain>.md` cập nhật khớp với code.
- [ ] Business rule liên quan được kiểm tra (ghi số Rule trong PR).
- [ ] Mọi tiêu chí chấp nhận (`US-xx-ACn`) của task PASS, có bằng chứng ghi trong PR (test hoặc bước kiểm tra thủ công).
- [ ] `./mvnw test` và/hoặc `npm run lint && npm run build` pass, và CI (`.github/workflows/ci.yml`) xanh trên PR.
- [ ] Không có secret, file tạm, `console.log`/`System.out.println` debug.
- [ ] PR đã review, **merge vào `main`**, và task được đánh dấu `[x]` ở `docs/sprints/sprint-plan.md` §6 trong chính PR đó.

Quy trình đầy đủ (vòng đời task, Definition of Ready, quản lý thay đổi, kiểm thử): [`docs/process/quy-trinh-du-an.md`](docs/process/quy-trinh-du-an.md).
