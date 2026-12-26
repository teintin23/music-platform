-- Owner: Tuan Anh - S3-TA-02: Admin stats seed plays
-- Generates ~20,000 plays over 60 days with skewed distribution.
-- ~70% are streams (second_listened >= 15), ~30% are non-streams (< 15).
-- Requires: 10_users.sql and 20_catalog.sql must run first.

\set ON_ERROR_STOP on

BEGIN;

SELECT setseed(0.42);

-- Clear existing plays and charts
DELETE FROM play;

TRUNCATE TABLE
    chart_listener,
    chart_artist,
    chart_song,
    chart
RESTART IDENTITY;

-- Generate ~20,000 plays over 60 days
INSERT INTO play (user_id, song_id, started_time, second_listened)
WITH
available_songs AS (
    SELECT
        song_id,
        ROW_NUMBER() OVER (ORDER BY song_id) AS rn,
        COUNT(*) OVER () AS total
    FROM song
    WHERE removed_by IS NULL
),
song_weights AS (
    SELECT
        song_id,
        CASE
            WHEN rn <= 10 THEN 60.0
            WHEN rn <= 25 THEN 25.0
            ELSE 15.0
        END AS weight
    FROM available_songs
),
normalized AS (
    SELECT
        song_id,
        SUM(weight) OVER (ORDER BY song_id) / NULLIF(SUM(weight) OVER (), 0) AS cum_prob
    FROM song_weights
),
available_users AS (
    SELECT user_id, ROW_NUMBER() OVER (ORDER BY user_id) - 1 AS rn, COUNT(*) OVER () AS n
    FROM app_user
),
random_plays AS (
    SELECT
        g AS play_num,
        random() AS song_rand,
        random() AS user_rand,
        random() AS time_rand,
        random() AS duration_rand
    FROM generate_series(1, 20000) AS g
),
chosen_songs AS (
    SELECT
        rp.play_num,
        rp.user_rand,
        rp.time_rand,
        rp.duration_rand,
        (
            SELECT n.song_id
            FROM normalized n
            WHERE n.cum_prob >= rp.song_rand
            ORDER BY n.cum_prob
            LIMIT 1
        ) AS song_id
    FROM random_plays rp
),
with_users AS (
    SELECT
        cs.song_id,
        (
            SELECT au.user_id
            FROM available_users au
            WHERE au.rn = floor(cs.user_rand * au.n)::int
            LIMIT 1
        ) AS user_id,
        cs.time_rand,
        cs.duration_rand
    FROM chosen_songs cs
)
SELECT
    w.user_id,
    w.song_id,
    NOW()
        - (floor(w.time_rand * 60)::int * INTERVAL '1 day')
        - (floor(random() * 86400)::int * INTERVAL '1 second')
        AS started_time,
    CASE
        WHEN w.duration_rand < 0.70 THEN 15 + floor(random() * 16)::int
        ELSE 1 + floor(random() * 14)::int
    END AS second_listened
FROM with_users w
WHERE w.user_id IS NOT NULL
  AND w.song_id IS NOT NULL
ON CONFLICT (user_id, song_id, started_time) DO NOTHING;

COMMIT;

-- Summary (outside transaction to avoid locking)
SELECT
    COUNT(*) AS total_plays,
    SUM(CASE WHEN second_listened >= 15 THEN 1 ELSE 0 END) AS total_streams,
    COUNT(DISTINCT song_id) AS songs_with_plays,
    COUNT(DISTINCT user_id) AS users_with_plays
FROM play;
