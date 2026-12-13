# docs/ — tài liệu cho người và AI agent

> **[SHARED]** Điểm vào của mọi tài liệu. Agent mới mở repo: đọc `AGENTS.md` (gốc repo) → file này → tài liệu của task.

## Thứ tự đọc theo loại việc

| Đang làm | Đọc |
|---|---|
| Bất kỳ task nào | `AGENTS.md` → `docs/sprints/sprint-plan.md` (task theo ID) → mục **Input** của task |
| Backend | + `docs/conventions/backend.md`, `docs/api/README.md`, `docs/api/<domain>.md`, `database/init.sql` |
| Frontend | + **`docs/conventions/design-system.md`** (bắt buộc cho mọi UI), `docs/conventions/frontend.md`, `docs/api/README.md` §4, `frontend/AGENTS.md` (Next.js 16) |
| Business logic | + `docs/spec/business-rules.md` (bản gốc: `Project Proposal - Group 5.pdf`) |
| Đổi contract / schema / dependency | AGENTS.md §5 (PR `shared:`), rồi ghi quyết định vào `docs/adr/` |

## Cây thư mục

```text
docs/
├── README.md                         [SHARED]  file này
├── Project Proposal - Group 5.pdf    [SHARED]  đặc tả gốc: nghiệp vụ, 28 rule, EERD, schema
├── ERD.drawio · ERD.png              [SHARED]
├── spec/
│   └── business-rules.md             [SHARED]  28 rule dạng text + nơi kiểm tra + owner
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
    └── 0001-monorepo-vertical-ownership.md
```

## Quy tắc cập nhật tài liệu

- Code thay đổi hành vi API → sửa `docs/api/<domain>.md` **trong cùng PR**. Đổi kiểu dùng chung ở `docs/api/README.md` → PR `shared:` riêng, merge trước.
- Xong task → đánh dấu `[x]` ở bảng §6 của `sprint-plan.md` trong cùng PR.
- Không chép nội dung giữa các file; trỏ link tới nguồn duy nhất.
