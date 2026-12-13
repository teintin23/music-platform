-- Owner: [Hoàng Anh] — accounts (app_user).
-- Mật khẩu mọi tài khoản mẫu: password123  (hash BCrypt $2a$, tương thích Spring BCryptPasswordEncoder)
-- Giữ cố định user_id để các file seed khác tham chiếu được.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO app_user (user_id, username, email, password_hash, role) VALUES
    (1, 'admin', 'admin@musicplatform.local', crypt('password123', gen_salt('bf', 10)), 'admin'),
    (2, 'mai',   'mai@musicplatform.local',   crypt('password123', gen_salt('bf', 10)), 'listener'),
    (3, 'tung',  'tung@musicplatform.local',  crypt('password123', gen_salt('bf', 10)), 'listener'),
    (4, 'minh',  'minh@musicplatform.local',  crypt('password123', gen_salt('bf', 10)), 'listener');

-- Đẩy sequence qua các id đã chèn tay
SELECT setval(pg_get_serial_sequence('app_user', 'user_id'), (SELECT max(user_id) FROM app_user));
