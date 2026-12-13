-- Owner: [Linh] — genre, artist, album, song, song_artist, song_genre.
-- Bài hát: chèn song + song_artist + song_genre trong CÙNG một BEGIN/COMMIT
-- (trigger deferred kiểm tra Rule 5, 8, 9 lúc COMMIT).
-- file_url = object key trong bucket S3 (vd: songs/1088924052.mp3).

INSERT INTO genre (genre_name) VALUES
    ('Pop'), ('Indie'), ('Rock'), ('Hip-Hop'), ('Ballad'), ('EDM'), ('R&B'), ('Jazz');

-- Artist profiles (artist_id = user_id của chủ tài khoản, xem 10_users.sql)
INSERT INTO artist (artist_id, artist_name) VALUES
    (2, 'Mai'),
    (3, 'Tùng');

-- TODO [Linh]: thêm album / song mẫu, ví dụ:
-- BEGIN;
-- INSERT INTO song (song_id, title, duration, file_url) VALUES (1, 'Late Bus', 30, 'songs/late-bus.mp3');
-- INSERT INTO song_artist VALUES (1, 2, 'main'), (1, 3, 'featured');
-- INSERT INTO song_genre (song_id, genre_id) SELECT 1, genre_id FROM genre WHERE genre_name IN ('Pop', 'Indie');
-- COMMIT;
-- SELECT setval(pg_get_serial_sequence('song', 'song_id'), (SELECT max(song_id) FROM song));
