-- =============================================================================
-- Index benchmark — bước 1: thêm dữ liệu lớn vào DB thử nghiệm.
-- Chạy trên BẢN SAO của music_platform (run.sh tự tạo music_platform_idx),
-- KHÔNG chạy trên DB demo.
--
-- Thêm 20.000 listener và ~3 triệu lượt nghe rải đều 365 ngày gần nhất.
-- Lượt nghe được ghi theo thứ tự thời gian, giống dữ liệu thật (play chỉ được
-- ghi nối vào cuối bảng), nên started_time có tương quan ~1.0 với thứ tự trên đĩa.
-- Index phụ được tạo SAU khi nạp để nạp nhanh hơn.
-- =============================================================================
\timing on

DROP INDEX IF EXISTS idx_play_started;
DROP INDEX IF EXISTS idx_play_song;
DROP INDEX IF EXISTS idx_play_user;

-- 20.000 listener giả (password_hash không dùng để đăng nhập)
INSERT INTO app_user (username, email, password_hash, role, created_time)
SELECT 'bench_' || g, 'bench_' || g || '@bench.local', 'x', 'listener', now() - interval '400 days'
FROM generate_series(1, 20000) g;

-- 3 triệu lượt nghe, user và bài chọn ngẫu nhiên, ghi theo thứ tự thời gian.
-- second_listened ngẫu nhiên từ 0 tới độ dài bài ngắn nhất, nên luôn hợp lệ với
-- trigger play_within_duration; với bài 30 giây thì khoảng một nửa là stream (>= 15).
INSERT INTO play (user_id, song_id, started_time, second_listened)
SELECT user_id, song_id, started_time, second_listened
FROM (
    SELECT u.ids[1 + floor(random() * array_length(u.ids, 1))::int] AS user_id,
           s.ids[1 + floor(random() * array_length(s.ids, 1))::int] AS song_id,
           now()::timestamp - random() * interval '365 days'          AS started_time,
           floor(random() * (m.d + 1))::int                            AS second_listened
    FROM generate_series(1, 3000000),
         (SELECT array_agg(user_id) AS ids FROM app_user)                     u,
         (SELECT array_agg(song_id) AS ids FROM song WHERE removed_by IS NULL) s,
         (SELECT min(duration) AS d FROM song)                                m
) gen
ORDER BY started_time
ON CONFLICT DO NOTHING;

-- Tạo lại đúng các index như database/init.sql
CREATE INDEX idx_play_started ON play(started_time);
CREATE INDEX idx_play_song    ON play(song_id, started_time);
CREATE INDEX idx_play_user    ON play(user_id, started_time);

VACUUM ANALYZE;

SELECT count(*)                                         AS plays,
       count(*) FILTER (WHERE second_listened >= 15)    AS streams,
       pg_size_pretty(pg_relation_size('play'))         AS table_size,
       pg_size_pretty(pg_indexes_size('play'))          AS indexes_size
FROM play;

SELECT attname AS column_name, round(correlation::numeric, 3) AS physical_order_correlation
FROM pg_stats WHERE tablename = 'play' ORDER BY attname;
