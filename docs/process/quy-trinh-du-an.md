# Quy trình phát triển dự án Muzique

> **[SHARED]** Tài liệu chung để cả 3 thành viên **làm và trả lời giống nhau** khi được hỏi về quy trình: theo mô hình nào, gồm những bước nào, ai làm gì, kiểm soát chất lượng và thay đổi ra sao.
> Số liệu lấy từ repo: [sprint-plan](../sprints/sprint-plan.md), [AGENTS.md](../../AGENTS.md), lịch sử commit/PR. Mục ghi *(đề xuất, nhóm cần chốt)* là chưa thống nhất — chốt xong thì bỏ nhãn.

**Quy tắc khi trả lời:** dùng đúng từ ngữ và số liệu ở đây. Câu hỏi về phần người khác phụ trách thì trả lời theo quy trình chung, rồi nói "phần đó do bạn X phụ trách". Không tự nghĩ ra số liệu mới.

## 1. Tóm tắt một phút

> Nhóm 3 người làm theo **Scrum rút gọn, lặp và tăng dần**, trong **8 ngày (13/12 – 20/12/2026)**: Sprint 0 dựng nền tảng, **3 sprint mỗi sprint 2 ngày**, 1 ngày buffer để nộp. Đầu vào là **Project Proposal** (mô tả nghiệp vụ, 28 business rule, EERD, schema), được chuyển thành **SRS** có mã yêu cầu (FR-xxx-nn), **user story** có tiêu chí chấp nhận (US-xx-ACn) và **contract API** chốt trước khi code. Phân công **theo lát dọc**: mỗi người sở hữu trọn một nhóm tính năng từ database đến giao diện, nên gần như không ai sửa file của người khác. Mỗi việc đi qua: **task trong sprint plan → nhánh riêng → code + test → pull request theo mẫu → review của code owner → merge vào `main` → integration check 21:00 → đánh dấu xong**. Cuối mỗi sprint có một **kịch bản demo** để nghiệm thu. Nhóm dùng AI agent để code, nhưng agent phải theo cùng luật (`AGENTS.md`) và code của agent cũng qua test và review như code người viết.

## 2. Mô hình quy trình và lý do chọn

**Mô hình:** lặp và tăng dần (iterative–incremental) theo Scrum rút gọn, có pha **đặc tả trước** (spec-first) và **contract trước** (contract-first).

| Câu hỏi | Câu trả lời chuẩn |
|---|---|
| Tại sao không Waterfall? | Chỉ có 8 ngày. Nếu làm tuần tự, cuối kỳ mới ghép thì không còn thời gian sửa. Theo sprint thì **sau mỗi sprint đã có một luồng chạy được từ đầu đến cuối** (S1: đăng ký → upload → phát → ghi play). |
| Tại sao vẫn viết đặc tả trước? | Môn học yêu cầu Proposal, EERD, schema. 28 rule và schema có trigger phải chốt trước để 3 người (và 3 AI agent) code song song mà không mâu thuẫn. |
| Tại sao sprint 2 ngày? | Khung thời gian 1 tuần; 3 sprint × 2 ngày cho mỗi sprint một mục tiêu demo được: *Walking skeleton*, *Feature complete*, *Analytics & release*. |
| Có làm Scrum đầy đủ không? | Không. Dùng phần cốt lõi: backlog có ưu tiên (sprint plan), sprint cố định có mục tiêu, sync hằng ngày, integration check hằng tối, demo cuối sprint, retro ngắn. Không có vai trò Scrum toàn thời gian. |
| Tại sao chia theo lát dọc mà không theo tầng (FE/BE)? | Chia theo tầng thì mỗi tính năng phải chờ 2 người và hay sửa chung file. Lát dọc: một người chịu trách nhiệm trọn tính năng, review đúng người nhờ CODEOWNERS ([ADR 0001](../adr/0001-monorepo-vertical-ownership.md)). |

## 3. Nhóm và vai trò

### 3.1 Sở hữu theo module (bản chính thức: [AGENTS.md §3](../../AGENTS.md#3-bản-đồ-sở-hữu-ownership-map))

| Thành viên | GitHub | Phụ trách |
|---|---|---|
| Hoàng Anh | `@teintin23` | Tài khoản, phân quyền (security, auth, user); thư viện cá nhân (playlist, liked, follow); API và UI kiểm duyệt; UI admin dashboard; UI kit + app shell; dữ liệu demo |
| Hoàng Mạnh Linh | `@manhlinh-1501` | Catalogue và artist workspace (upload, album); tìm kiếm, trang artist/album/genre; lưu file (S3) |
| Đào Tuấn Anh | `@TuanAnhDao` | Player và ghi lượt nghe; charts và scheduler; thống kê listener; artist analytics; API thống kê admin |

### 3.2 Vai trò quy trình *(đề xuất, nhóm cần chốt)*

| Vai trò | Đề xuất | Việc cụ thể |
|---|---|---|
| Product Owner (giữ SRS, user story, ưu tiên) | Hoàng Anh | Chốt yêu cầu, quyết định M/S/C, tăng phiên bản SRS khi yêu cầu đổi |
| Điều phối / integrator (Scrum Master) | Hoàng Anh | Chủ trì sync 09:00, chạy integration check 21:00, theo dõi cổng phụ thuộc trong sprint plan |
| Người giữ contract theo domain | Mỗi owner với `docs/api/<domain>.md` của mình | Đổi contract qua PR `shared:` trước khi đổi code |
| Thành viên phát triển | Cả 3 | Làm trong vùng của mình, review chéo theo CODEOWNERS |

Lý do đề xuất: Hoàng Anh soạn Sprint 0 (scaffold, AGENTS.md, sprint plan, contract chung) và sở hữu phần lớn file `[SHARED]` bản đầu (AGENTS.md §5).

## 4. Giai đoạn và thời gian

### 4.1 Kế hoạch (nguồn: [sprint-plan §1](../sprints/sprint-plan.md#1-lịch-tổng-thể))

| Giai đoạn | Ngày | Sản phẩm bàn giao |
|---|---|---|
| Khởi tạo (trước Sprint 0) | 13/11 – 22/11 | Proposal, EERD, bảng ban đầu (`create tables with attributes`) |
| Sprint 0 | CN 13/12 | Monorepo, Docker Compose, schema + trigger, AGENTS.md, CODEOWNERS, sprint plan, contract API |
| S1 — Walking skeleton | 14 – 15/12 | Đăng ký/đăng nhập → tạo artist profile → upload → "Newest releases" → phát → play được ghi |
| S2 — Feature complete | 16 – 17/12 | Playlist/like/follow, search & browse, trang artist/album, studio, kiểm duyệt, chart 00:00, thống kê listener |
| S3 — Analytics & release | 18 – 19/12 | Artist analytics, admin dashboard, 177 bài demo, bug bash, **code freeze T7 19/12 18:00**, tập demo |
| Buffer | CN 20/12 | Chỉ sửa lỗi chặn demo, nộp bài |

Chi tiết từng task (Input → Output → AC → nhánh → commit): [sprint-plan §3–5](../sprints/sprint-plan.md).

### 4.2 Tiến độ thực tế (bằng chứng trên GitHub, cập nhật 16/12)

| Ngày | Việc đã làm |
|---|---|
| 13/11 | Khởi tạo repo, Proposal và EERD, bảng ban đầu |
| 20 – 22/11 | Nhánh thử nghiệm `Skeleton_spring_board`, `sprint2-album-song-API` (trước khi có quy ước nhánh; không merge) |
| 13/12 | Sprint 0: scaffold (`3ddc441`), PR #1 sprint plan + contract + tài liệu agent; Hoàng Anh làm S1-HA-01…05 trên các nhánh `hoanganh/*` |
| 14/12 | Tuấn Anh: contract playback/chart/stats (S1-TA-01), ghi lượt nghe (S1-TA-02), player (S1-TA-03) |
| 16/12 | PR #3 ghi lượt nghe merge vào `main`; chart job (S2-TA-01) đã push |

Khi được hỏi *"sao thực tế khác kế hoạch"*: Scrum cho phép kéo việc sớm khi xong trước (Tuấn Anh làm S2-TA-01 ngay sau S1); contract đã chốt từ Sprint 0 nên mỗi người code song song trên interface và mock, không phải chờ nhau.

## 5. Bộ tài liệu và nguồn sự thật

Mỗi loại thông tin chỉ có **một** nơi gốc; nơi khác trỏ link, không chép.

```mermaid
flowchart LR
  P[Proposal PDF<br/>nghiệp vụ, 28 rule, EERD] --> SRS[SRS<br/>FR, NFR, use case]
  P --> BR[business-rules.md<br/>rule → nơi kiểm tra → owner]
  SRS --> US[user-stories.md<br/>US-xx-ACn]
  BR --> US
  SRS --> API[docs/api<br/>contract]
  US --> SP[sprint-plan.md<br/>task S#-XX-nn]
  API --> SP
  SP --> CODE[Code + test<br/>DisplayName mang AC]
  CODE --> PR[Pull request<br/>task, FR, AC, bằng chứng]
  ADR[docs/adr<br/>quyết định kỹ thuật] -.-> CODE
```

| Câu hỏi | Nơi trả lời |
|---|---|
| Hệ thống phải làm gì, chất lượng ra sao? | [SRS](../spec/srs.md) |
| Luật nghiệp vụ nào, kiểm ở đâu, ai làm? | [business-rules.md](../spec/business-rules.md) |
| Khi nào một tính năng được coi là đúng? | [user-stories.md](../spec/user-stories.md) (AC) |
| API trông thế nào? | [docs/api/](../api/README.md) |
| Ai làm gì, khi nào, file nào? | [sprint-plan.md](../sprints/sprint-plan.md), [AGENTS.md §3](../../AGENTS.md) |
| Tại sao kiến trúc như vậy? | [docs/adr/](../adr/) |
| Code viết thế nào, giao diện trông thế nào? | [docs/conventions/](../conventions/backend.md) |
| AI agent làm việc theo bước nào? | [sdd-protocol.md](sdd-protocol.md) |

## 6. Vòng đời một yêu cầu

```mermaid
flowchart LR
  A[FR trong SRS<br/>+ AC trong user story] --> B[Task trong sprint plan<br/>Input/Output/AC]
  B --> C[Nhánh owner/type/mô-tả]
  C --> D[Code + test<br/>chạy kiểm tra local]
  D --> E[PR theo template<br/>task, FR, AC, bằng chứng]
  E --> F[Review của code owner]
  F --> G[Merge vào main]
  G --> H[Integration check 21:00]
  H --> I[Đánh dấu x trong<br/>sprint-plan §6]
```

| Bước | Việc | Ai | Quy tắc / công cụ |
|---|---|---|---|
| 1 | Yêu cầu có mã FR, ưu tiên M/S/C, có story và AC | PO | [SRS](../spec/srs.md), [user-stories](../spec/user-stories.md) |
| 2 | Task có Input, Output (file được sửa), AC, tên nhánh, commit message, phụ thuộc | Owner, duyệt khi lập kế hoạch sprint | [sprint-plan](../sprints/sprint-plan.md) |
| 3 | Kiểm tra **Definition of Ready** (§6.1) trước khi bắt đầu | Owner | |
| 4 | `git switch main && git pull --rebase && git switch -c <owner>/<type>/<mô-tả>`; nhiều agent trên một máy thì dùng `git worktree` | Owner | AGENTS.md §6 |
| 5 | Code và test theo [SDD protocol](sdd-protocol.md); commit Conventional Commits có scope module: `feat(library): playlists API (Rules 15-18)` | Owner (+ AI agent) | [conventions](../conventions/backend.md) |
| 6 | Mở PR vào `main`, < ~400 dòng, điền template: task, FR, AC, Rule, bằng chứng test, ảnh nếu đổi UI | Owner | `.github/pull_request_template.md` |
| 7 | Review: code owner của mọi file bị sửa duyệt; PR `shared:` cần 2 người còn lại | CODEOWNERS | Review trong ≤ 2 giờ (sprint-plan §1) |
| 8 | Merge vào `main` khi đủ duyệt và **CI xanh** (job `backend` + `frontend`) | Owner | `.github/workflows/ci.yml`. CI đỏ thì không merge. Không push thẳng `main`, không `--force` |
| 9 | Integration check trên `main` theo [checklist](../sprints/sprint-plan.md#7-checklist-integration-chạy-mỗi-tối-2100-và-trước-demo) | Integrator | Lỗi thuộc vùng ai người đó sửa đầu giờ sáng |
| 10 | Đánh dấu `[x]` ở sprint-plan §6 **trong chính PR** hoàn thành task | Owner | |

**Truy vết yêu cầu → code:** FR → US-xx-ACn → task S#-XX-nn → nhánh → PR (ghi task, AC) → test có `@DisplayName("US-xx-ACn …")`. Ví dụ: FR-PLY-02 → US-06 → S1-TA-02 → `tuananh/feat/record-play` → PR #3.

### 6.1 Definition of Ready (task được phép bắt đầu)

- [ ] Có FR và story với AC đo được (hoặc là task nền tảng ghi rõ Output).
- [ ] Contract liên quan trong `docs/api/` đã merge, hoặc task chính là task chốt contract.
- [ ] Phụ thuộc đã merge, hoặc có cách mock (`@MockitoBean` cho interface `api/`, dữ liệu giả trong component — xoá trước khi merge).
- [ ] Biết rõ file nào được sửa; cần sửa file ngoài vùng thì đã báo owner.

### 6.2 Definition of Done (bản chính thức: [AGENTS.md §7](../../AGENTS.md#7-definition-of-done))

Một task **xong** khi: mọi AC của task PASS và có bằng chứng · chỉ sửa file trong vùng (hoặc PR `shared:` riêng) · contract `docs/api/<domain>.md` khớp code · rule liên quan có test mang số rule · `./mvnw test` và/hoặc `npm run lint && npm run build` pass · PR đã review và **merge vào `main`** · đi qua integration check không lỗi · đã đánh dấu ở sprint-plan §6.

## 7. Quản lý thay đổi

| Thay đổi | Cách làm | Ví dụ |
|---|---|---|
| Yêu cầu (FR, NFR, AC) | PR `shared:` sửa SRS (tăng phiên bản ở §7 của SRS) + user story + sprint plan nếu ảnh hưởng task. Merge trước, code sau | SRS 1.0 (16/12): chuyển Proposal §4 thành FR có mã |
| Business rule | Không tự đổi nội dung 28 rule (đã nộp trong Proposal). Diễn giải thêm thì ghi ở cột "Kiểm tra ở đâu" qua PR `shared:` | |
| Contract API | PR `shared:` sửa `docs/api/*.md` trước, merge, rồi mới sửa code. Không đổi contract âm thầm trong PR tính năng | Thêm mã lỗi = 1 dòng enum + 1 dòng ở `docs/api/README.md` |
| Schema (`init.sql`) | PR `shared:` riêng, review đủ 3 người; ghi lệnh reset trong PR; mọi người `docker compose down -v && docker compose up -d` sau khi pull | |
| Dependency, cấu hình | PR `shared:` sửa `pom.xml`/`package.json`/`application.yml`/`docker-compose.yml` | `seed-media` service (S3-HA-01) |
| Quyết định kỹ thuật | Viết ADR mới theo [mẫu](../adr/0000-template.md); quyết định cũ bị thay thì đổi trạng thái thành *Superseded by NNNN*, không xoá | ADR 0001: RustFS thay MinIO |
| Quy tắc giao diện | PR `shared:` sửa `design-system.md` trước, rồi mới sửa màn hình | |

## 8. Đảm bảo chất lượng

### 8.1 Các mức kiểm thử

| Mức | Công cụ | Nội dung | Ai |
|---|---|---|---|
| Unit (service) | JUnit 5 + Mockito | Logic rule, mock interface `api/` của module khác | Owner module |
| Controller | `@WebMvcTest` + `@MockitoBean CurrentUserProvider` | Mã HTTP, `ErrorResponse`, phân quyền 401/403 | Owner module |
| Tích hợp DB | `@SpringBootTest` trên PostgreSQL của Docker Compose, `@Transactional` rollback | Native SQL (chart, stats), trigger, transaction | Owner module |
| Ràng buộc DB | Trigger/constraint trong `init.sql` | Lớp chặn cuối cho rule cấu trúc ([ADR 0002](../adr/0002-business-rules-in-database.md)) | Cả nhóm (PR `shared:`) |
| Frontend tĩnh | ESLint + `next build` (type check) | Lỗi kiểu, lỗi lint | Owner trang |
| CI | GitHub Actions ([`ci.yml`](../../.github/workflows/ci.yml)) | Mỗi PR và mỗi push vào `main`: `docker compose up` (init.sql + seed) → `./mvnw test`; `npm ci` → `lint` → `build` | Tự động |
| Tích hợp hệ thống | [Checklist 21:00](../sprints/sprint-plan.md#7-checklist-integration-chạy-mỗi-tối-2100-và-trước-demo) trên `main` sau reset DB | Luồng xuyên module, AC giao diện | Integrator, cả nhóm |
| Kiểm thử chéo | Bug bash S3-ALL (T7 10:00–12:00) | Mỗi người test vùng của người khác, mở issue | Cả nhóm |
| Nghiệm thu | Kịch bản demo cuối mỗi sprint, `demo-script.md` (S3) | Đi lại luồng của sprint | Cả nhóm |

Mục tiêu: **mỗi rule ≥ 1 test mang số rule** (NFR-MNT-02); mỗi AC có test mang ID hoặc bước kiểm tra thủ công ghi trong PR. Lệnh liệt kê AC chưa có test: [user-stories](../spec/user-stories.md#cách-viết-và-truy-vết-tiêu-chí).

### 8.2 Review code

- Người review đọc theo thứ tự: AC trong PR có bằng chứng không → chỉ sửa đúng vùng → contract khớp → rule có test → không lộ secret, không debug log → UI theo design system.
- Bình luận chặn merge ghi rõ "blocking"; góp ý nhỏ ghi "nit".
- Code do AI agent viết được review như code người viết; người mở PR chịu trách nhiệm về nó.

### 8.3 Quản lý lỗi

- Lỗi phát hiện ngoài task đang làm → mở issue bằng mẫu [Bug](../../.github/ISSUE_TEMPLATE/bug.md), gán owner theo vùng, ghi Rule/AC bị vi phạm.
- Mức độ: **Chặn demo** (sửa ngay, kể cả sau code freeze, cần 2 approve) · **Cao** (sai rule/dữ liệu, sửa trong sprint) · **Thấp** (giao diện, chữ; xếp vào S3-L-01 hoặc tương đương).
- Sửa lỗi: nhánh `<owner>/fix/<mô-tả>`, commit `fix(<module>): …`, PR ghi `Fixes #<issue>`.

## 9. Nhịp làm việc

| Hoạt động | Khi nào | Bao lâu | Kết quả |
|---|---|---|---|
| Lập kế hoạch sprint | Đầu mỗi sprint (sáng T2, T4, T6) | 15–30 phút | Xác nhận task, phụ thuộc, cổng merge của sprint |
| Sync | 09:00 hằng ngày | 15 phút | Hôm qua merge gì, hôm nay task nào, đang bị chặn bởi ai |
| Review PR | Liên tục | ≤ 2 giờ từ lúc mở PR | PR được duyệt hoặc yêu cầu sửa |
| Integration check | 21:00 hằng ngày | 30 phút | Kết quả checklist; lỗi giao cho owner |
| Demo sprint | Tối ngày cuối sprint (15/12, 17/12, 19/12) | 15 phút | Kịch bản demo của sprint chạy được = sprint đạt |
| Retro | Ngay sau demo sprint | 10 phút | 1 điều giữ, 1 điều sửa cho sprint sau *(đề xuất, nhóm cần chốt)* |

## 10. Công cụ

| Mục đích | Công cụ |
|---|---|
| Đặc tả | Proposal PDF (bản nộp), Markdown trong `docs/spec/` (bản làm việc), ERD bằng draw.io |
| Backlog, kế hoạch | `docs/sprints/sprint-plan.md` (task, trạng thái) |
| Mã nguồn, review | GitHub: nhánh, pull request, CODEOWNERS; issue chỉ dùng cho lỗi |
| Tài liệu API | `docs/api/*.md` (contract), Swagger `/swagger-ui.html` (sinh từ code) |
| Môi trường dev | Docker Compose (PostgreSQL, pgAdmin, RustFS), Maven wrapper, npm |
| Quyết định kỹ thuật | ADR trong `docs/adr/` |
| AI agent | Claude Code, Codex, Cursor… theo `AGENTS.md` và [SDD protocol](sdd-protocol.md) |

## 11. Rủi ro và cách xử lý

| Rủi ro | Khả năng | Ảnh hưởng | Cách xử lý |
|---|---|---|---|
| Thời gian rất ngắn (8 ngày) | Cao | Cao | Walking skeleton ở S1; M trước, S sau; code freeze 19/12 18:00; buffer 20/12 |
| Người này chờ module người kia | Cao | Cao | Contract và interface `api/` chốt ở Sprint 0; mock khi phụ thuộc chưa merge; cổng phụ thuộc có giờ cụ thể |
| Sửa chung file, conflict | Trung bình | Trung bình | Sở hữu lát dọc, CODEOWNERS, file `[SHARED]` chỉ sửa qua PR `shared:` |
| AI agent sửa ngoài vùng hoặc đoán sai API mới (Spring Boot 4, Next.js 16) | Trung bình | Cao | AGENTS.md luật vàng, task ghi rõ Output, lưu ý phiên bản trong conventions và `frontend/AGENTS.md`, review bắt buộc |
| Sai số liệu chart/thống kê | Trung bình | Cao | Rule viết thành AC có số cụ thể; test với dữ liệu tự tạo; seed ≈ 20.000 play để kiểm bằng mắt |
| Dữ liệu demo thiếu hoặc lỗi | Thấp | Cao | Seed sinh bằng tool (`tools/seed`), chạy lại được từ máy sạch; tập demo trên `git clone` mới |
| `main` bị vỡ do ghép code của nhiều người | Trung bình | Cao | CI chạy cho mọi PR và mỗi push vào `main`; kiểm tra local trước PR (AGENTS.md §2.6); integration check hằng tối |

## 12. Câu hỏi thường gặp — câu trả lời chuẩn

**Chung**

1. **Nhóm theo mô hình nào?** Scrum rút gọn, lặp và tăng dần, có pha đặc tả và chốt contract ở đầu. Sprint 0 + 3 sprint × 2 ngày + 1 ngày buffer, 13/12 – 20/12.
2. **Dự án gồm những bước nào?** Proposal (nghiệp vụ, rule, EERD, schema) → SRS + user story + contract → Sprint 0 dựng nền → 3 sprint phát triển → bug bash, code freeze → demo. Mỗi sprint: lập kế hoạch → code → integration check hằng tối → demo → retro.
3. **Ai làm gì?** Chia theo lát dọc (§3.1). Ai sở hữu module nào thì review PR của module đó (CODEOWNERS).
4. **Quản lý yêu cầu thế nào?** Mỗi yêu cầu có mã FR và ưu tiên MoSCoW trong SRS, có user story với tiêu chí chấp nhận dạng Cho/khi/thì, được gán vào task trong sprint plan. Mọi test, PR trích số Rule và ID tiêu chí.
5. **Yêu cầu thay đổi thì sao?** Sửa đặc tả trước qua PR `shared:` (tăng phiên bản SRS), rồi mới sửa code (§7).
6. **Theo dõi tiến độ thế nào?** Bảng §6 trong sprint plan (đánh dấu trong PR hoàn thành task), PR trên GitHub, sync 09:00, integration check 21:00, demo cuối sprint.
7. **Làm sao không dẫm chân nhau?** Sở hữu lát dọc; module backend gọi nhau chỉ qua package `api/`; entity tham chiếu nhau bằng ID; file chung chỉ sửa qua PR `shared:`.
8. **Đảm bảo chất lượng thế nào?** CI GitHub Actions chạy test backend và lint/build frontend cho mọi PR (đỏ thì không merge), test theo rule và tiêu chí chấp nhận, ràng buộc DB làm lớp chặn cuối, review của code owner, integration check hằng tối trên DB reset sạch, bug bash chéo, kịch bản demo.
9. **Quyết định kỹ thuật lớn ghi ở đâu?** ADR trong `docs/adr/` (bối cảnh, quyết định, hệ quả).
10. **Có dùng AI không?** Có, mỗi người dùng AI agent để code. Agent đọc `AGENTS.md`, làm theo [SDD protocol](sdd-protocol.md), chỉ sửa file trong vùng owner; code của agent qua cùng test và review như code người viết.
11. **Rủi ro lớn nhất?** Thời gian và phụ thuộc giữa module; xử lý bằng contract-first, mock và cổng phụ thuộc có giờ (§11).

**Kỹ thuật**

12. **Tại sao rule kiểm ở cả DB lẫn code?** DB là lớp chặn cuối, đúng cả khi ghi bằng seed hay SQL tay; code kiểm trước để trả mã lỗi rõ ràng thay vì 500 ([ADR 0002](../adr/0002-business-rules-in-database.md)).
13. **Tại sao trạng thái artist không nằm trong JWT?** Tạo artist profile xong không phải đăng nhập lại; backend hỏi `CatalogQueryApi.isArtist` ([ADR 0003](../adr/0003-stateless-jwt-auth.md)).
14. **Chart tính thế nào?** Scheduler 00:00 tính sẵn 9 chart vào bảng snapshot trong 1 transaction; trang chart chỉ đọc ([ADR 0004](../adr/0004-daily-chart-snapshots.md)).
15. **"Gỡ" bài là xoá à?** Không, là soft delete ghi admin và thời điểm; lịch sử play và chart giữ nguyên ([ADR 0005](../adr/0005-soft-delete-moderation.md)).

## 13. Việc cần chốt

Những chỗ repo và thực tế chưa khớp. Không chốt thì mỗi người sẽ trả lời một kiểu.

- [ ] **Chốt vai trò PO / điều phối** (§3.2) và bỏ nhãn đề xuất.
- [ ] **Merge các nhánh S1 của Hoàng Anh vào `main`.** Sprint plan §6 đánh dấu S1-HA-01…05 là xong, nhưng các PR đang xếp chồng lên nhau (PR #2 merge vào `hoanganh/feat/app-shell`, chưa vào `main`). Theo DoD, task chỉ xong khi đã merge vào `main`.
- [ ] **Dọn nhánh cũ** `Skeleton_spring_board`, `sprint2-album-song-API` (tạo 20–22/11, trước quy ước nhánh `<owner>/<type>/<mô-tả>`): xoá hoặc ghi chú là không dùng.
- [x] **CI trên GitHub Actions**: `.github/workflows/ci.yml` (PR `hoanganh/chore/ci`, 16/12).
- [ ] **`main` đang build frontend lỗi** (phát hiện khi thử CI, 16/12): `types/chart.ts`, `playback.ts`, `stats.ts` import `@/types/user` và `@/types/catalog` chưa có trên `main`. Hết lỗi khi chuỗi S1 của Hoàng Anh (`types/user.ts`) và contract S1-L-01 của Linh (`types/catalog.ts`) được merge.
- [ ] **Bật branch protection cho `main`**: Require PR + Require review from Code Owners (ghi chú đầu `.github/CODEOWNERS`) + Require status checks `backend`, `frontend`.
- [ ] **Frontend chưa có test tự động.** AC giao diện hiện kiểm tra thủ công; nếu muốn Playwright cho 1 luồng chính mỗi vai trò thì cần PR `shared:` thêm dependency.
- [ ] **NFR-PER-02** (< 1 giây cho chart/thống kê): chốt con số hoặc bỏ.
- [ ] **US-11-AC3**: Linh chốt `limit` > 50 trả 400 hay tự giới hạn.
- [ ] **Mục 9 (nhịp làm việc)**: chỉ khẳng định những buổi nhóm thật sự làm; sửa dòng nào không đúng.
