-- =============================================================================
-- Seed data entrypoint. [SHARED] — chỉ thêm/bớt dòng \ir, KHÔNG viết INSERT ở đây.
-- Mỗi người viết dữ liệu mẫu trong file riêng của mình ở database/seed/.
-- Thứ tự quan trọng (khoá ngoại): users -> catalog -> library -> plays.
-- Chạy tự động sau init.sql khi container postgres khởi tạo lần đầu.
-- Chạy lại thủ công: docker compose down -v && docker compose up -d
-- =============================================================================
\set ON_ERROR_STOP on

\ir seed/10_users.sql
\ir seed/20_catalog.sql
\ir seed/30_library.sql
\ir seed/40_plays.sql
