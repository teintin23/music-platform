-- Owner: [Tuấn Anh] — play history (chart_* do ChartScheduler sinh, không seed).

-- TODO [Tuấn Anh]: sinh lịch sử nghe mẫu bằng generate_series khi đã có song, ví dụ:
-- INSERT INTO play (user_id, song_id, started_time, second_listened)
-- SELECT 4, 1, now() - (g || ' hours')::interval, 15 + (g % 16)
-- FROM generate_series(1, 200) AS g;
