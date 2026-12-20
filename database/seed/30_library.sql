-- Owner: [Hoàng Anh] — playlist, playlist_song, liked_song, follow (Rules 15-18).
-- Dữ liệu demo sinh bằng truy vấn trên catalog của 20_catalog.sql: không gõ cứng song_id,
-- chọn "ngẫu nhiên" bằng công thức theo id nên lần nào chạy cũng ra cùng một kết quả.
-- Thời gian rải trong ~60 ngày trước lúc seed để dashboard có follower mới 7/30 ngày (Rule 20).
-- Chỉ listener (gồm artist, Rule 1) mới có thư viện; admin không có. Bỏ qua bài/artist đã bị gỡ.

-- ---------------------------------------------------------------------------
-- Follow (Rule 18)
-- ---------------------------------------------------------------------------
INSERT INTO follow (user_id, artist_id, followed_time) VALUES
    (4, 2, now() - interval '20 days'),   -- minh follows Mai
    (4, 3, now() - interval '3 days'),    -- minh follows Tung
    (3, 2, now() - interval '12 days'),   -- tung follows Mai
    (2, 3, now() - interval '40 days');   -- mai follows Tung

-- Mỗi listener theo dõi ~7 artist khác mình.
INSERT INTO follow (user_id, artist_id, followed_time)
SELECT u.user_id, a.artist_id,
       now() - make_interval(days => (u.user_id * 17 + a.artist_id * 29) % 60,
                             hours => (u.user_id + a.artist_id) % 24)
FROM app_user u
JOIN artist a ON a.artist_id <> u.user_id AND a.removed_time IS NULL
WHERE u.role = 'listener'
  AND (u.user_id * 7 + a.artist_id * 3) % 11 = 0
ON CONFLICT (user_id, artist_id) DO NOTHING;

-- ---------------------------------------------------------------------------
-- Liked songs (Rule 17): tài khoản demo mai/tung/minh ~30 bài, listener khác ~9 bài.
-- ---------------------------------------------------------------------------
INSERT INTO liked_song (user_id, song_id, liked_time)
SELECT u.user_id, s.song_id,
       now() - make_interval(days => (u.user_id * 13 + s.song_id * 7) % 45,
                             hours => (u.user_id + s.song_id) % 24)
FROM app_user u
JOIN song s ON s.removed_time IS NULL
WHERE u.role = 'listener'
  AND CASE WHEN u.user_id IN (2, 3, 4) THEN (u.user_id * 5 + s.song_id) % 6 = 0
           ELSE (u.user_id * 37 + s.song_id * 11) % 19 = 0 END;

-- ---------------------------------------------------------------------------
-- Playlist (Rule 15) + bài trong playlist (Rule 16), theo thể loại.
-- ---------------------------------------------------------------------------
CREATE TEMP TABLE seed_playlist (
    user_id   INT,
    name      VARCHAR(100),
    is_public BOOLEAN,
    genres    TEXT[],
    size      INT,
    days_ago  INT
);

INSERT INTO seed_playlist VALUES
    (4, 'Chill cuối tuần',       TRUE,  ARRAY['Pop', 'Indie Pop'],                              12, 25),
    (4, 'Nhạc Hàn & Á',          FALSE, ARRAY['K-Pop', 'Asian Music'],                          10, 18),
    (4, 'Tập gym',               TRUE,  ARRAY['Dance', 'Electro', 'Techno/House', 'Rap/Hip Hop'], 10, 6),
    (2, 'Cảm hứng sáng tác',     TRUE,  ARRAY['Singer & Songwriter', 'Indie Pop/Folk', 'Ballad'], 10, 30),
    (2, 'Nghe khi chạy bộ',      FALSE, ARRAY['Dance', 'Pop'],                                  8, 9),
    (3, 'R&B đêm muộn',          TRUE,  ARRAY['R&B', 'Jazz'],                                   10, 21),
    (3, 'Rock & Alternative',    TRUE,  ARRAY['Rock', 'Alternative', 'Indie Rock'],             12, 14),
    (5, 'V-Pop hôm nay',         TRUE,  ARRAY['Asian Music', 'Pop'],                            8, 11),
    (6, 'Rap Việt',              TRUE,  ARRAY['Rap/Hip Hop'],                                   6, 4),
    (8, 'Pop quốc tế',           TRUE,  ARRAY['Pop', 'R&B'],                                    8, 33);

WITH created AS (
    INSERT INTO playlist (user_id, name, is_public, created_time)
    SELECT user_id, name, is_public, now() - make_interval(days => days_ago)
    FROM seed_playlist
    RETURNING playlist_id, user_id, name, created_time
),
candidates AS (
    SELECT c.playlist_id, c.created_time, s.song_id,
           row_number() OVER (PARTITION BY c.playlist_id
                              ORDER BY (s.song_id * 31 + c.playlist_id * 7) % 97, s.song_id) AS rn,
           sp.size
    FROM created c
    JOIN seed_playlist sp ON sp.user_id = c.user_id AND sp.name = c.name
    JOIN song s ON s.removed_time IS NULL
    WHERE EXISTS (SELECT 1 FROM song_genre sg JOIN genre g ON g.genre_id = sg.genre_id
                  WHERE sg.song_id = s.song_id AND g.genre_name = ANY (sp.genres))
)
INSERT INTO playlist_song (playlist_id, song_id, added_time, position)
SELECT playlist_id, song_id, created_time + make_interval(hours => rn::int), rn
FROM candidates
WHERE rn <= size;

DROP TABLE seed_playlist;
