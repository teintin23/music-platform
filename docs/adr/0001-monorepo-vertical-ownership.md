# ADR 0001 — Monorepo, sở hữu theo lát dọc (vertical slice)

- Trạng thái: Accepted (Sprint 0)
- Bối cảnh: 3 người, mỗi người dùng AI agent code song song; cần tránh conflict file.
- Quyết định:
  1. Một repo chứa `backend/`, `frontend/`, `database/`, `docs/`.
  2. Mỗi người sở hữu trọn một nhóm tính năng từ backend đến frontend (AGENTS.md §3), không chia theo tầng.
  3. Backend là modular monolith: module gọi nhau qua package `api/`, entity tham chiếu nhau bằng ID.
  4. Schema duy nhất ở `database/init.sql` (Hibernate `validate`); seed tách file theo owner.
  5. Object storage dùng RustFS (S3-compatible) vì MinIO đã ngừng phát hành Docker image community; code dùng S3 API nên có thể đổi lại MinIO/AWS S3.
- Hệ quả: file [SHARED] rất ít và chỉ đổi qua PR `shared:`; CODEOWNERS ép đúng người review.
