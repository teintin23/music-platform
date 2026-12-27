# docs/ — tài liệu cho người và AI agent

> **[SHARED]** Điểm vào của mọi tài liệu. Agent mới mở repo: đọc `AGENTS.md` (gốc repo) → file này → tài liệu của task.

## Thứ tự đọc theo loại việc

| Đang làm | Đọc |
|---|---|
| Bất kỳ task nào | `AGENTS.md` → `docs/sprints/sprint-plan.md` (task theo ID) → mục **Input** của task → **`docs/process/sdd-protocol.md`** (các bước làm và báo kết quả) |
| Hiểu yêu cầu / viết test | `docs/spec/srs.md` (FR, NFR) → `docs/spec/user-stories.md` (tiêu chí chấp nhận `US-xx-ACn`) → `docs/spec/business-rules.md` |
| Backend | + `docs/conventions/backend.md`, `docs/api/README.md`, `docs/api/<domain>.md`, `database/init.sql`, `docs/adr/` |
| Frontend | + **`docs/conventions/design-system.md`** (bắt buộc cho mọi UI), `docs/conventions/frontend.md`, `docs/api/README.md` §4, `frontend/AGENTS.md` (Next.js 16) |
| Đổi yêu cầu / contract / schema / dependency | `docs/process/quy-trinh-du-an.md` §7 (PR `shared:`), rồi ghi quyết định vào `docs/adr/` theo `0000-template.md` |
| Trả lời câu hỏi về quy trình nhóm | `docs/process/quy-trinh-du-an.md` (§1 tóm tắt, §12 câu trả lời chuẩn) |

## Cây thư mục

```text
docs/
├── README.md                         [SHARED]  file này
├── Project Proposal - Group 5.pdf    [SHARED]  đặc tả gốc đã nộp: nghiệp vụ, 28 rule, EERD, schema
├── ERD.drawio · ERD.png              [SHARED]
├── spec/                             YÊU CẦU — nguồn sự thật
│   ├── srs.md                        [SHARED]  SRS: phạm vi, actor, use case, FR/NFR có mã, ma trận phân quyền
│   ├── business-description.md       [SHARED]  mô tả nghiệp vụ bản mới nhất (khớp ERD + init.sql), thay mục 2 của proposal
│   ├── business-rules.md             [SHARED]  28 rule dạng text + nơi kiểm tra + owner
│   └── user-stories.md               [SHARED]  US-01…US-17, tiêu chí chấp nhận US-xx-ACn, bảng truy vết
├── process/                          QUY TRÌNH
│   ├── quy-trinh-du-an.md            [SHARED]  mô hình, vai trò, vòng đời task, DoR/DoD, thay đổi, kiểm thử, rủi ro, FAQ
│   └── sdd-protocol.md               [SHARED]  giao thức spec-driven cho AI agent
├── conventions/
│   ├── backend.md                    [SHARED]  cấu trúc module, code mẫu, test, lưu ý Spring Boot 4
│   ├── frontend.md                   [SHARED]  page/component/service/types, lưu ý Next.js 16
│   └── design-system.md              [SHARED]  design system Muzique: màu, chữ, bố cục, component
├── design/
│   └── muzique-reference.png         [SHARED]  ảnh giao diện tham chiếu
├── api/                              CONTRACT — code phải khớp 100%
│   ├── README.md                     [SHARED]  quy ước HTTP, kiểu dùng chung, mã lỗi, interface gọi chéo module
│   ├── auth.md · user.md · library.md · admin.md       [Hoàng Anh]
│   ├── catalog.md · search.md · storage.md             [Linh]
│   └── playback.md · chart.md · stats.md               [Tuấn Anh]
├── sprints/
│   ├── sprint-plan.md                [SHARED]  task S1–S3: input → output → AC → branch/commit
│   └── demo-script.md                [Hoàng Anh]  kịch bản demo (S3)
└── adr/                              [SHARED]  quyết định kiến trúc NNNN-tieu-de.md
    ├── 0000-template.md              mẫu ADR
    ├── 0001-monorepo-vertical-ownership.md
    ├── 0002-business-rules-in-database.md
    ├── 0003-stateless-jwt-auth.md
    ├── 0004-daily-chart-snapshots.md
    └── 0005-soft-delete-moderation.md
```

## Truy vết từ yêu cầu đến code

`Proposal` → `FR-xxx-nn` (srs.md) → `US-xx-ACn` (user-stories.md) → task `S#-XX-nn` (sprint-plan.md) → nhánh + PR (ghi task, AC) → test có `@DisplayName("US-xx-ACn …")`. Chi tiết: [quy-trinh-du-an.md §6](process/quy-trinh-du-an.md#6-vòng-đời-một-yêu-cầu).

## Quy tắc cập nhật tài liệu

- Code thay đổi hành vi API → sửa `docs/api/<domain>.md` **trong cùng PR**. Đổi kiểu dùng chung ở `docs/api/README.md` → PR `shared:` riêng, merge trước.
- Đổi yêu cầu → sửa `srs.md` (tăng phiên bản ở §7) và `user-stories.md` trong cùng PR `shared:`, merge trước khi sửa code. ID tiêu chí không đánh số lại.
- Xong task → đánh dấu `[x]` ở bảng §6 của `sprint-plan.md` trong cùng PR.
- Quyết định kỹ thuật mới hoặc thay thế quyết định cũ → ADR mới; không sửa ADR đã Accepted.
- Không chép nội dung giữa các file; trỏ link tới nguồn duy nhất.
