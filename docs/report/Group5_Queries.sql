-- =============================================================================
-- MUZIQUE - QUERIES OF THE APPLICATION
-- Class 171193, Group 5. PostgreSQL 17. Run Group5_Muzique.sql first.
--
-- 37 queries, numbered as in the report:
--     A  Hoàng Anh (202417093)          HA1 to HA13
--     B  Hoàng Mạnh Linh (202517022)    L1 to L12
--     C  Đào Tuấn Anh (202417098)       TA1 to TA12
--
-- The queries are written in their general form. A name after a colon, such as :user_id, is a
-- PARAMETER: the application fills in its value for each request. The lines \set above a query only
-- give example values, so that the file can be run:
--     psql -d muzique -v ON_ERROR_STOP=1 -f Group5_Queries.sql
-- The Query Tool of pgAdmin does not know \set. There, copy one query and replace each :name by a
-- value, or run this file in the PSQL Tool of pgAdmin with \i.
--
-- Queries that write data run between BEGIN and ROLLBACK, so the demo data stays as it was.
-- =============================================================================

-- =============================================================================
-- A. Hoàng Anh (202417093)
-- =============================================================================

-- HA1. Check whether a username is taken
-- Function: Account: register. Rules: 2.
\set username '\'New_Listener\''
SELECT EXISTS (SELECT 1 FROM app_user
               WHERE upper(username) = upper(:username)) AS taken;

-- HA2. Create an account
-- Function: Account: register. Rules: 2, 3.
\set username '\'newlistener\''
\set email '\'newlistener@example.com\''
\set password_hash '\'$2a$10$hashproducedbytheapplication\''
BEGIN;
INSERT INTO app_user (username, email, password_hash, role)
VALUES (:username, :email, :password_hash, 'listener')
RETURNING user_id, created_time;
ROLLBACK;

-- HA3. List my playlists, newest first
-- Function: Library: playlists. Rules: 15.
\set user_id 4
SELECT playlist_id, name, is_public, created_time
FROM playlist
WHERE user_id = :user_id
ORDER BY created_time DESC, playlist_id DESC;

-- HA4. List the songs of a playlist in order
-- Function: Library: playlists. Rules: 16.
\set playlist_id 1
SELECT ps.position, s.song_id, s.title, s.duration
FROM playlist_song ps
JOIN song s ON s.song_id = ps.song_id
WHERE ps.playlist_id = :playlist_id AND s.removed_by IS NULL
ORDER BY ps.position;

-- HA5. Find the last position in a playlist
-- Function: Library: playlists. Rules: 16.
\set playlist_id 1
SELECT COALESCE(MAX(position), 0) AS last_position
FROM playlist_song
WHERE playlist_id = :playlist_id;

-- HA6. Add a song to a playlist
-- Function: Library: playlists. Rules: 16.
\set playlist_id 1
\set song_id 1
\set position 13
BEGIN;
INSERT INTO playlist_song (playlist_id, song_id, position)
VALUES (:playlist_id, :song_id, :position);
ROLLBACK;

-- HA7. Move the songs after a removed song up by one
-- Function: Library: playlists. Rules: 16.
\set playlist_id 1
\set position 3
BEGIN;
UPDATE playlist_song
SET position = position - 1
WHERE playlist_id = :playlist_id AND position > :position;
ROLLBACK;

-- HA8. Which songs on the screen do I like?
-- Function: Library: liked songs. Rules: 17.
\set user_id 4
\set song_ids '1, 2, 3, 4, 5, 10, 16'
SELECT song_id
FROM liked_song
WHERE user_id = :user_id AND song_id IN (:song_ids);

-- HA9. Follow an artist
-- Function: Library: following. Rules: 18.
\set user_id 4
\set artist_id 5
BEGIN;
INSERT INTO follow (user_id, artist_id)
VALUES (:user_id, :artist_id);
ROLLBACK;

-- HA10. Count the followers of an artist
-- Function: Library: following. Rules: 18.
\set artist_id 16
SELECT COUNT(*) AS followers
FROM follow
WHERE artist_id = :artist_id;

-- HA11. Unlike a song
-- Function: Library: liked songs. Rules: 17.
\set user_id 4
\set song_id 4
BEGIN;
DELETE FROM liked_song
WHERE user_id = :user_id AND song_id = :song_id;
ROLLBACK;

-- HA12. Remove a song from the catalogue
-- Function: Admin: catalogue. Rules: 28.
\set admin_id 1
\set song_id 1
BEGIN;
UPDATE song
SET removed_by = :admin_id
WHERE song_id = :song_id AND removed_by IS NULL;
ROLLBACK;

-- HA13. List the genres with their number of songs
-- Function: Admin: genres. Rules: 11.
SELECT g.genre_id, g.genre_name,
       (SELECT COUNT(*) FROM song_genre sg WHERE sg.genre_id = g.genre_id) AS song_count
FROM genre g
ORDER BY g.genre_name;

-- =============================================================================
-- B. Hoàng Mạnh Linh (202517022)
-- =============================================================================

-- L1. Newest releases with every credited artist
-- Function: Discovery: home page. Rules: 9, 10, 28.
\set size 20
SELECT s.song_id, s.title, s.uploaded_time,
       (SELECT STRING_AGG(a.artist_name, ', ' ORDER BY (sa.credit_role = 'main') DESC, a.artist_name)
        FROM song_artist sa JOIN artist a ON a.artist_id = sa.artist_id
        WHERE sa.song_id = s.song_id AND a.removed_by IS NULL) AS artists
FROM song s
LEFT JOIN album al ON al.album_id = s.album_id
WHERE s.removed_by IS NULL
  AND (al.album_id IS NULL OR al.removed_by IS NULL)
  AND EXISTS (SELECT 1 FROM song_artist m JOIN artist ma ON ma.artist_id = m.artist_id
              WHERE m.song_id = s.song_id AND m.credit_role = 'main' AND ma.removed_by IS NULL)
ORDER BY s.uploaded_time DESC, s.song_id DESC
LIMIT :size;

-- L2. Browse the songs of a genre, one page
-- Function: Discovery: browse. Rules: 5, 28.
\set genre_id 3
\set page 0
\set size 20
SELECT s.song_id, s.title, s.uploaded_time
FROM song s
LEFT JOIN album al ON al.album_id = s.album_id
WHERE s.removed_by IS NULL
  AND (al.album_id IS NULL OR al.removed_by IS NULL)
  AND EXISTS (SELECT 1 FROM song_artist m JOIN artist ma ON ma.artist_id = m.artist_id
              WHERE m.song_id = s.song_id AND m.credit_role = 'main' AND ma.removed_by IS NULL)
  AND EXISTS (SELECT 1 FROM song_genre sg WHERE sg.song_id = s.song_id AND sg.genre_id = :genre_id)
ORDER BY s.uploaded_time DESC, s.song_id DESC
LIMIT :size OFFSET :page * :size;

-- L3. Genres with the number of visible songs
-- Function: Discovery: browse. Rules: 5, 28.
SELECT g.genre_id, g.genre_name, COUNT(v.song_id) AS song_count
FROM genre g
LEFT JOIN (SELECT sg.genre_id, s.song_id
           FROM song_genre sg
           JOIN song s        ON s.song_id = sg.song_id
           LEFT JOIN album al ON al.album_id = s.album_id
           WHERE s.removed_by IS NULL
             AND (al.album_id IS NULL OR al.removed_by IS NULL)
             AND EXISTS (SELECT 1 FROM song_artist m JOIN artist ma ON ma.artist_id = m.artist_id
                         WHERE m.song_id = s.song_id AND m.credit_role = 'main' AND ma.removed_by IS NULL)
          ) v ON v.genre_id = g.genre_id
GROUP BY g.genre_id
ORDER BY g.genre_name;

-- L4. Search songs by keyword
-- Function: Discovery: search. Rules: 28.
\set keyword '\'love\''
\set size 10
SELECT s.song_id, s.title
FROM song s
LEFT JOIN album al ON al.album_id = s.album_id
WHERE s.title ILIKE '%' || :keyword || '%' ESCAPE '!'
  AND s.removed_by IS NULL
  AND (al.album_id IS NULL OR al.removed_by IS NULL)
  AND EXISTS (SELECT 1 FROM song_artist m JOIN artist ma ON ma.artist_id = m.artist_id
              WHERE m.song_id = s.song_id AND m.credit_role = 'main' AND ma.removed_by IS NULL)
ORDER BY CASE WHEN s.title ILIKE :keyword || '%' ESCAPE '!' THEN 0 ELSE 1 END, s.title, s.song_id
LIMIT :size;

-- L5. Search albums with their song count
-- Function: Discovery: search. Rules: 6, 7, 28.
\set keyword '\'love\''
\set size 10
SELECT al.album_id, al.title, a.artist_name,
       (SELECT COUNT(*) FROM song s
        WHERE s.album_id = al.album_id AND s.removed_by IS NULL) AS song_count
FROM album al
JOIN artist a ON a.artist_id = al.artist_id
WHERE al.title ILIKE '%' || :keyword || '%'
  AND al.removed_by IS NULL AND a.removed_by IS NULL
ORDER BY al.title, al.album_id
LIMIT :size;

-- L6. Track list of an album with total length
-- Function: Discovery: album page. Rules: 6, 28.
\set album_id 6
SELECT ROW_NUMBER() OVER (ORDER BY s.uploaded_time, s.song_id) AS track_no,
       s.song_id, s.title, s.duration,
       SUM(s.duration) OVER ()                                 AS album_seconds
FROM song s
JOIN album al ON al.album_id = s.album_id
JOIN artist a ON a.artist_id = al.artist_id
WHERE al.album_id = :album_id
  AND s.removed_by IS NULL AND al.removed_by IS NULL AND a.removed_by IS NULL
ORDER BY track_no;

-- L7. Artist page: singles and appearances
-- Function: Discovery: artist page. Rules: 6, 8, 9, 28.
\set artist_id 16
SELECT s.song_id, s.title, c.credit_role, al.title AS album
FROM song_artist c
JOIN song s        ON s.song_id = c.song_id
LEFT JOIN album al ON al.album_id = s.album_id
WHERE c.artist_id = :artist_id
  AND (c.credit_role = 'featured' OR s.album_id IS NULL)
  AND s.removed_by IS NULL
  AND (al.album_id IS NULL OR al.removed_by IS NULL)
  AND EXISTS (SELECT 1 FROM song_artist m JOIN artist ma ON ma.artist_id = m.artist_id
              WHERE m.song_id = s.song_id AND m.credit_role = 'main' AND ma.removed_by IS NULL)
ORDER BY s.uploaded_time DESC, s.song_id DESC;

-- L8. Publish a song with its credits and genres
-- Function: Studio: upload. Rules: 5, 6, 8, 9, 10.
\set title '\'Late Bus\''
\set duration 25
\set file_url '\'songs/late-bus.mp3\''
\set artist_id 2
\set featured_id 3
\set genre_ids '1, 2'
BEGIN;
WITH new_song AS (
    INSERT INTO song (title, duration, file_url)      -- no album: a single
    VALUES (:title, :duration, :file_url)
    RETURNING song_id
), credits AS (
    INSERT INTO song_artist (song_id, artist_id, credit_role)
    SELECT n.song_id, c.artist_id, c.credit_role
    FROM new_song n, (VALUES (:artist_id, 'main'), (:featured_id, 'featured')) AS c(artist_id, credit_role)
    RETURNING song_id
)
INSERT INTO song_genre (song_id, genre_id)
SELECT n.song_id, g.genre_id
FROM new_song n JOIN genre g ON g.genre_id IN (:genre_ids)
RETURNING song_id, genre_id;
SET CONSTRAINTS ALL IMMEDIATE;                        -- run the deferred checks now
ROLLBACK;

-- L9. Edit a song: replace its genres
-- Function: Studio: edit song. Rules: 5, 9.
\set song_id 1
\set artist_id 5
\set genre_ids '1, 3'
BEGIN;
DELETE FROM song_genre sg
USING song_artist sa
WHERE sg.song_id = :song_id
  AND sa.song_id = sg.song_id AND sa.credit_role = 'main'   -- only the main artist may edit
  AND sa.artist_id = :artist_id;                                     -- the artist who is logged in
INSERT INTO song_genre (song_id, genre_id)
SELECT :song_id, genre_id FROM genre WHERE genre_id IN (:genre_ids);
SET CONSTRAINTS ALL IMMEDIATE;
SELECT g.genre_name FROM song_genre sg JOIN genre g USING (genre_id) WHERE sg.song_id = :song_id;
ROLLBACK;

-- L10. My songs with their stream counts
-- Function: Studio: my songs. Rules: 8, 13.
\set artist_id 8
SELECT s.song_id, s.title, c.credit_role, COALESCE(p.streams, 0) AS streams
FROM song_artist c
JOIN song s ON s.song_id = c.song_id AND s.removed_by IS NULL
LEFT JOIN LATERAL (SELECT COUNT(*) AS streams
                   FROM play
                   WHERE play.song_id = s.song_id AND second_listened >= 15) p ON TRUE
WHERE c.artist_id = :artist_id
ORDER BY s.uploaded_time DESC, s.song_id DESC;

-- L11. Create an artist profile once
-- Function: Studio: become an artist. Rules: 1, 4.
\set user_id 4
\set artist_name '\'Minh Official\''
BEGIN;
INSERT INTO artist (artist_id, artist_name)
VALUES (:user_id, :artist_name)
ON CONFLICT (artist_id) DO NOTHING;            -- 0 rows = the profile already exists
SELECT u.user_id, u.username, u.role, a.artist_name
FROM app_user u JOIN artist a ON a.artist_id = u.user_id
WHERE u.user_id = :user_id;
ROLLBACK;

-- L12. Credits of all songs on a page in one query
-- Function: Discovery: every song list. Rules: 8, 9, 28.
\set song_ids '1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20'
SELECT c.song_id, a.artist_id, a.artist_name, c.credit_role
FROM song_artist c
JOIN artist a ON a.artist_id = c.artist_id
WHERE c.song_id IN (:song_ids)
  AND (c.credit_role = 'main' OR a.removed_by IS NULL)
ORDER BY c.song_id, CASE c.credit_role WHEN 'main' THEN 0 ELSE 1 END, a.artist_name;

-- =============================================================================
-- C. Đào Tuấn Anh (202417098)
-- =============================================================================

-- TA1. Record a play exactly once
-- Function: Playback: record a play. Rules: 12, 13, 14.
\set user_id 4
\set song_id 1
\set started_time 'date_trunc(\'second\', now()::timestamp)'
\set second_listened 15
BEGIN;
INSERT INTO play (user_id, song_id, started_time, second_listened)
VALUES (:user_id, :song_id, :started_time, :second_listened)
ON CONFLICT (user_id, song_id, started_time) DO NOTHING;
INSERT INTO play (user_id, song_id, started_time, second_listened)   -- the client retries
VALUES (:user_id, :song_id, :started_time, :second_listened)
ON CONFLICT (user_id, song_id, started_time) DO NOTHING;             -- INSERT 0 0
ROLLBACK;

-- TA2. Listening history, newest first
-- Function: Statistics: listener. Rules: 13, 14, 26.
\set user_id 4
\set days 30
\set page 0
\set size 20
SELECT p.started_time, s.title, p.second_listened, p.second_listened >= 15 AS is_stream
FROM play p
JOIN song s ON s.song_id = p.song_id
WHERE p.user_id = :user_id
  AND p.started_time >= now() - :days * INTERVAL '1 day' AND p.started_time < now()
ORDER BY p.started_time DESC
LIMIT :size OFFSET :page * :size;

-- TA3. Top genres of a listener
-- Function: Statistics: listener. Rules: 13, 26.
\set user_id 4
\set days 30
\set size 5
SELECT g.genre_name, COUNT(*) AS streams,
       ROUND(100.0 * COUNT(*) / SUM(COUNT(*)) OVER (), 1) AS percent
FROM play p
JOIN song s        ON s.song_id = p.song_id AND s.removed_by IS NULL
JOIN song_genre sg ON sg.song_id = p.song_id
JOIN genre g       ON g.genre_id = sg.genre_id
WHERE p.user_id = :user_id AND p.second_listened >= 15
  AND p.started_time >= now() - :days * INTERVAL '1 day'
GROUP BY g.genre_id
ORDER BY streams DESC, g.genre_name
LIMIT :size;

-- TA4. Listening time per week
-- Function: Statistics: listener. Rules: 13, 26.
\set user_id 4
SELECT date_trunc('week', p.started_time)::date AS week_start,
       SUM(p.second_listened)                   AS seconds,
       COUNT(*)                                 AS streams
FROM play p
WHERE p.user_id = :user_id AND p.second_listened >= 15
  AND p.started_time >= date_trunc('week', now()) - INTERVAL '8 weeks'
GROUP BY week_start
HAVING SUM(p.second_listened) > 0
ORDER BY week_start;

-- TA5. Build the top 10 song chart of the last 7 days
-- Function: Charts: nightly job. Rules: 13, 21, 23, 24.
BEGIN;
DELETE FROM chart WHERE chart_type = 'song' AND period = 'last_7_days' AND generated_time = current_date;
WITH new_chart AS (
    INSERT INTO chart (chart_type, period, generated_time)
    VALUES ('song', 'last_7_days', current_date)
    RETURNING chart_id
), totals AS (
    SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener,
           SUM(p.second_listened) AS total_listening_time, MAX(p.started_time) AS reached_time
    FROM play p JOIN song s ON s.song_id = p.song_id
    WHERE p.second_listened >= 15 AND s.removed_by IS NULL
      AND p.started_time >= current_date - 7 AND p.started_time < current_date
    GROUP BY p.song_id
), ranked AS (
    SELECT t.*, ROW_NUMBER() OVER (ORDER BY total_stream DESC, distinct_listener DESC,
                                            reached_time, song_id) AS chart_rank
    FROM totals t
)
INSERT INTO chart_song (chart_id, song_id, chart_rank, total_stream, distinct_listener,
                        total_listening_time, reached_time, previous_rank)
SELECT n.chart_id, r.song_id, r.chart_rank, r.total_stream, r.distinct_listener,
       r.total_listening_time, r.reached_time, prev.chart_rank
FROM ranked r
CROSS JOIN new_chart n
LEFT JOIN chart_song prev
       ON prev.song_id = r.song_id
      AND prev.chart_id = (SELECT chart_id FROM chart
                           WHERE chart_type = 'song' AND period = 'last_7_days'
                             AND generated_time < current_date
                           ORDER BY generated_time DESC LIMIT 1)
WHERE r.chart_rank <= 10
RETURNING chart_rank, song_id, total_stream, previous_rank;
ROLLBACK;

-- TA6. Top 10 artists, crediting collaborations
-- Function: Charts: nightly job. Rules: 13, 22, 23.
SELECT a.artist_name, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener,
       SUM(p.second_listened) AS total_listening_time, MAX(p.started_time) AS reached_time
FROM play p
JOIN song s         ON s.song_id = p.song_id  AND s.removed_by IS NULL
JOIN song_artist sa ON sa.song_id = p.song_id             -- one row per credited artist
JOIN artist a       ON a.artist_id = sa.artist_id AND a.removed_by IS NULL
WHERE p.second_listened >= 15
  AND p.started_time >= date_trunc('month', now())
GROUP BY a.artist_id
ORDER BY total_stream DESC, distinct_listener DESC, reached_time, a.artist_id
LIMIT 10;

-- TA7. Show the current chart with movement
-- Function: Charts: chart page. Rules: 21, 24.
\set period '\'last_7_days\''
SELECT cs.chart_rank, s.title, cs.total_stream, cs.previous_rank,
       CASE WHEN cs.previous_rank IS NULL           THEN 'new'
            WHEN cs.previous_rank > cs.chart_rank   THEN 'up'
            WHEN cs.previous_rank < cs.chart_rank   THEN 'down'
            ELSE 'unchanged' END AS movement
FROM chart_song cs
JOIN song s ON s.song_id = cs.song_id
WHERE cs.chart_id = (SELECT chart_id FROM chart
                     WHERE chart_type = 'song' AND period = :period
                     ORDER BY generated_time DESC LIMIT 1)
ORDER BY cs.chart_rank;

-- TA8. Monthly listeners of an artist
-- Function: Statistics: artist. Rules: 13, 25, 27.
\set artist_id 6
SELECT COUNT(DISTINCT p.user_id) AS monthly_listeners
FROM play p
JOIN song_artist sa ON sa.song_id = p.song_id
JOIN song s         ON s.song_id = p.song_id
WHERE sa.artist_id = :artist_id
  AND p.second_listened >= 15 AND s.removed_by IS NULL
  AND p.started_time >= now() - INTERVAL '30 days' AND p.started_time < now();

-- TA9. Songs of an artist ranked against the previous period
-- Function: Statistics: artist. Rules: 13, 19, 24.
\set artist_id 16
\set days 30
WITH cur AS (
    SELECT p.song_id, COUNT(*) AS streams
    FROM play p
    JOIN song_artist sa ON sa.song_id = p.song_id
    JOIN song s         ON s.song_id = p.song_id
    WHERE sa.artist_id = :artist_id AND s.removed_by IS NULL AND p.second_listened >= 15
      AND p.started_time >= now() - :days * INTERVAL '1 day' AND p.started_time < now()
    GROUP BY p.song_id
), prev AS (
    SELECT p.song_id, COUNT(*) AS streams
    FROM play p
    JOIN song_artist sa ON sa.song_id = p.song_id
    JOIN song s         ON s.song_id = p.song_id
    WHERE sa.artist_id = :artist_id AND s.removed_by IS NULL AND p.second_listened >= 15
      AND p.started_time >= now() - 2 * :days * INTERVAL '1 day' AND p.started_time < now() - :days * INTERVAL '1 day'
    GROUP BY p.song_id
), ranked AS (
    SELECT song_id, COALESCE(cur.streams, 0) AS streams, COALESCE(prev.streams, 0) AS prev_streams,
           ROW_NUMBER() OVER (ORDER BY COALESCE(cur.streams, 0)  DESC, song_id) AS rank,
           ROW_NUMBER() OVER (ORDER BY COALESCE(prev.streams, 0) DESC, song_id) AS prev_rank
    FROM cur FULL JOIN prev USING (song_id)
)
SELECT r.rank, s.title, r.streams, r.prev_streams,
       CASE WHEN r.prev_streams > 0 THEN r.prev_rank END AS prev_rank
FROM ranked r JOIN song s USING (song_id)
ORDER BY r.rank
LIMIT 10;

-- TA10. Streams by hour of day
-- Function: Statistics: artist. Rules: 13, 19.
\set artist_id 16
\set days 30
SELECT h.hour, COUNT(x.song_id) AS streams
FROM generate_series(0, 23) AS h(hour)
LEFT JOIN (SELECT p.song_id, EXTRACT(HOUR FROM p.started_time)::int AS hour
           FROM play p
           JOIN song_artist sa ON sa.song_id = p.song_id
           JOIN song s         ON s.song_id = p.song_id
           WHERE sa.artist_id = :artist_id AND p.second_listened >= 15 AND s.removed_by IS NULL
             AND p.started_time >= now() - :days * INTERVAL '1 day') x ON x.hour = h.hour
GROUP BY h.hour
ORDER BY h.hour;

-- TA11. Platform streams per day, zero days included
-- Function: Statistics: admin. Rules: 13, 26.
\set days 7
SELECT d.day::date AS day, COALESCE(p.streams, 0) AS streams
FROM generate_series(current_date - (:days - 1), current_date, INTERVAL '1 day') AS d(day)
LEFT JOIN (SELECT started_time::date AS day, COUNT(*) AS streams
           FROM play
           WHERE second_listened >= 15
             AND started_time >= current_date - (:days - 1) AND started_time < current_date + 1
           GROUP BY 1) p ON p.day = d.day::date
ORDER BY d.day;

-- TA12. Followers of every artist, with new followers
-- Function: Statistics: admin. Rules: 18, 20, 26.
\set size 20
SELECT a.artist_id, a.artist_name,
       COUNT(f.user_id)                                                               AS followers,
       COUNT(*) FILTER (WHERE f.followed_time >= now() - INTERVAL '7 days')  AS new_7d,
       COUNT(*) FILTER (WHERE f.followed_time >= now() - INTERVAL '30 days') AS new_30d
FROM artist a
LEFT JOIN follow f ON f.artist_id = a.artist_id
WHERE a.removed_by IS NULL
GROUP BY a.artist_id
ORDER BY followers DESC, a.artist_id
LIMIT :size;
