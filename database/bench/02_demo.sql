-- =============================================================================
-- Index benchmark — bước 2: trình bày trực tiếp, chạy tay từng khối trên music_platform_idx
-- (pgAdmin: chọn DB music_platform_idx, bôi đen một khối rồi F5).
--
-- Mỗi cặp: chạy với đủ index, rồi bỏ index TRONG TRANSACTION và ROLLBACK (index quay lại ngay).
-- Đọc: dòng "Index Scan using ..." hay "Seq Scan on play", và "Execution Time" ở cuối plan.
-- Chạy mỗi câu 2 lần, lấy lần thứ hai (lần đầu còn đọc từ đĩa).
--
-- Các id dưới đây đúng với seed hiện tại; nếu seed đổi, lấy lại bằng:
SELECT (SELECT user_id FROM app_user WHERE username = 'bench_777') AS sample_user,
       (SELECT sa.artist_id FROM song_artist sa JOIN song s USING (song_id) WHERE s.removed_by IS NULL
        GROUP BY sa.artist_id HAVING count(*) = 1 ORDER BY sa.artist_id LIMIT 1) AS one_song_artist;
-- =============================================================================

-- 1) Dashboard admin: stream theo ngày, 7 ngày gần nhất  → idx_play_started
EXPLAIN ANALYZE
SELECT TO_CHAR(started_time, 'YYYY-MM-DD') AS date, COUNT(*) AS streams
FROM play
WHERE second_listened >= 15 AND started_time >= now()::date - 7 AND started_time < now()::date + 1
GROUP BY 1 ORDER BY 1;

BEGIN;
DROP INDEX idx_play_started;
EXPLAIN ANALYZE
SELECT TO_CHAR(started_time, 'YYYY-MM-DD') AS date, COUNT(*) AS streams
FROM play
WHERE second_listened >= 15 AND started_time >= now()::date - 7 AND started_time < now()::date + 1
GROUP BY 1 ORDER BY 1;
ROLLBACK;

-- 2) Chart bài hát trong 1 ngày  → idx_play_started (bỏ nó thì PostgreSQL chuyển sang idx_play_song;
--    bỏ cả hai mới thấy quét toàn bảng)
EXPLAIN ANALYZE
SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener
FROM play p JOIN song s ON p.song_id = s.song_id
WHERE p.second_listened >= 15 AND p.started_time >= now()::date - 1 AND p.started_time < now()::date
  AND s.removed_by IS NULL
GROUP BY p.song_id ORDER BY total_stream DESC, distinct_listener DESC LIMIT 10;

BEGIN;
DROP INDEX idx_play_started;
DROP INDEX idx_play_song;
EXPLAIN ANALYZE
SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener
FROM play p JOIN song s ON p.song_id = s.song_id
WHERE p.second_listened >= 15 AND p.started_time >= now()::date - 1 AND p.started_time < now()::date
  AND s.removed_by IS NULL
GROUP BY p.song_id ORDER BY total_stream DESC, distinct_listener DESC LIMIT 10;
ROLLBACK;

-- 3) Artist analytics: tổng stream 30 ngày của một artist có 1 bài  → idx_play_song
EXPLAIN ANALYZE
SELECT COUNT(*) FROM play p
JOIN song_artist sa ON p.song_id = sa.song_id JOIN song s ON p.song_id = s.song_id
WHERE sa.artist_id = 6 AND p.second_listened >= 15
  AND p.started_time >= now() - interval '30 days' AND p.started_time < now() AND s.removed_by IS NULL;

BEGIN;
DROP INDEX idx_play_song;
EXPLAIN ANALYZE
SELECT COUNT(*) FROM play p
JOIN song_artist sa ON p.song_id = sa.song_id JOIN song s ON p.song_id = s.song_id
WHERE sa.artist_id = 6 AND p.second_listened >= 15
  AND p.started_time >= now() - interval '30 days' AND p.started_time < now() AND s.removed_by IS NULL;
ROLLBACK;

-- 4) Lịch sử nghe của một user  → idx_play_user GẦN NHƯ THỪA: bỏ nó, khoá chính
--    (user_id, song_id, started_time) vẫn tìm theo user_id gần như nhanh bằng
EXPLAIN ANALYZE
SELECT started_time, second_listened, song_id FROM play
WHERE user_id = 854 AND started_time >= now() - interval '90 days' AND started_time < now()
ORDER BY started_time DESC LIMIT 20;

BEGIN;
DROP INDEX idx_play_user;
EXPLAIN ANALYZE
SELECT started_time, second_listened, song_id FROM play
WHERE user_id = 854 AND started_time >= now() - interval '90 days' AND started_time < now()
ORDER BY started_time DESC LIMIT 20;
ROLLBACK;

-- 5) Index không phải lúc nào cũng thắng: query chart đầy đủ trong 30 ngày lọc ra ~8% bảng;
--    phần lớn thời gian nằm ở COUNT(DISTINCT) và sắp xếp, nên index chỉ nhanh hơn quét toàn bảng một chút
EXPLAIN ANALYZE
SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener,
       SUM(p.second_listened) AS total_listening_time, MAX(p.started_time) AS reached_time
FROM play p JOIN song s ON p.song_id = s.song_id
WHERE p.second_listened >= 15 AND p.started_time >= now()::date - 30 AND p.started_time < now()::date
  AND s.removed_by IS NULL
GROUP BY p.song_id ORDER BY total_stream DESC, distinct_listener DESC, reached_time ASC, p.song_id ASC LIMIT 10;

BEGIN;
DROP INDEX idx_play_started;
DROP INDEX idx_play_song;
EXPLAIN ANALYZE
SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener,
       SUM(p.second_listened) AS total_listening_time, MAX(p.started_time) AS reached_time
FROM play p JOIN song s ON p.song_id = s.song_id
WHERE p.second_listened >= 15 AND p.started_time >= now()::date - 30 AND p.started_time < now()::date
  AND s.removed_by IS NULL
GROUP BY p.song_id ORDER BY total_stream DESC, distinct_listener DESC, reached_time ASC, p.song_id ASC LIMIT 10;
ROLLBACK;

-- 6) Cái giá của index: dung lượng so với bảng
SELECT indexrelname AS index, pg_size_pretty(pg_relation_size(indexrelid)) AS size
FROM pg_stat_user_indexes WHERE relname = 'play'
UNION ALL SELECT 'bảng play (heap)', pg_size_pretty(pg_relation_size('play'));
