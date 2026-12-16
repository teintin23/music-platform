# Muzique — Music Streaming Platform (Group 5)

Web nghe nhạc: Listener · Artist · Admin. Giao diện: [`docs/conventions/design-system.md`](docs/conventions/design-system.md). Đặc tả: [`docs/Project Proposal - Group 5.pdf`](docs/Project%20Proposal%20-%20Group%205.pdf).

**Trước khi code (người hoặc AI agent): đọc [`AGENTS.md`](AGENTS.md)** — bản đồ sở hữu thư mục, ranh giới module, quy trình PR.

## Yêu cầu

- Docker Desktop · JDK 21+ · Node.js 22+ · Git (Windows: dùng Git Bash cho `setup.sh`)

## Chạy lần đầu

```bash
git clone https://github.com/teintin23/music-platform.git && cd music-platform
docker compose up -d                    # PostgreSQL + pgAdmin + S3 storage, tự chạy init.sql + seed.sql

cd backend && ./mvnw spring-boot:run    # http://localhost:8080/swagger-ui.html   (Windows CMD: mvnw.cmd)
cd frontend && npm install && npm run dev   # http://localhost:3000
```

| Dịch vụ | URL | Đăng nhập |
|---|---|---|
| PostgreSQL | `localhost:5433` / db `music_platform` | `music` / `music` |
| pgAdmin | http://localhost:5050 | `admin@musicplatform.dev` / `admin` (server đã cấu hình sẵn, mật khẩu DB: `music`) |
| S3 storage (RustFS) | API http://localhost:9000 · console http://localhost:9001/rustfs/console/ | `rustfsadmin` / `rustfsadmin` |
| Backend | http://localhost:8080 | seed: `admin`, `mai`, `tung`, `minh` / `password123` |
| Frontend | http://localhost:3000 | |

Postgres dùng cổng host **5433** để không đụng PostgreSQL cài sẵn trên máy (5432). Đổi port khác: `cp .env.example .env`, sửa `POSTGRES_PORT`, và đặt cùng biến môi trường đó cho backend (IDE run config hoặc `application-local.yml`).

Reset database sau khi `init.sql`/seed đổi: `docker compose down -v && docker compose up -d`.

## Phân công

| Thành viên | Vùng sở hữu |
|---|---|
| Hoàng Anh | Tài khoản, phân quyền, thư viện cá nhân (playlist, liked, follow), kiểm duyệt admin, UI admin dashboard, UI kit + app shell, dữ liệu demo |
| Linh | Catalogue, artist workspace (upload), tìm kiếm & khám phá, lưu file nhạc |
| Tuấn Anh | Player & lượt nghe, charts, thống kê listener/artist, API thống kê cho admin dashboard |

Chi tiết từng thư mục: [AGENTS.md §3](AGENTS.md#3-bản-đồ-sở-hữu-ownership-map).

## Tài liệu dự án

| Tài liệu | Nội dung |
|---|---|
| [`docs/spec/srs.md`](docs/spec/srs.md) | Đặc tả yêu cầu (SRS): phạm vi, use case, yêu cầu chức năng/phi chức năng có mã |
| [`docs/spec/user-stories.md`](docs/spec/user-stories.md) | User story và tiêu chí chấp nhận, bảng truy vết |
| [`docs/spec/business-rules.md`](docs/spec/business-rules.md) | 28 business rule, nơi kiểm tra, owner |
| [`docs/sprints/sprint-plan.md`](docs/sprints/sprint-plan.md) | Kế hoạch sprint, task theo ID, checklist tích hợp |
| [`docs/process/quy-trinh-du-an.md`](docs/process/quy-trinh-du-an.md) | Quy trình phát triển: mô hình, vai trò, vòng đời task, kiểm thử, rủi ro |
| [`docs/api/`](docs/api/README.md) · [`docs/adr/`](docs/adr/) | Contract API · quyết định kiến trúc |

Mục lục đầy đủ và thứ tự đọc: [`docs/README.md`](docs/README.md).
