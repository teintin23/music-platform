#!/usr/bin/env bash
# =============================================================================
# Index benchmark cho bảng play: dựng DB thử nghiệm rồi đo từng query có/không index.
#
#   database/bench/run.sh          # dựng DB thử nghiệm (~5 phút) rồi đo
#   database/bench/run.sh setup    # chỉ dựng DB thử nghiệm
#   database/bench/run.sh measure  # chỉ đo (DB thử nghiệm đã có)
#
# Cần docker compose đang chạy (container mp-postgres) và DB demo music_platform đã seed.
# DB thử nghiệm là bản sao riêng (mặc định music_platform_idx); DB demo không bị đụng.
# Mỗi kịch bản "bỏ index" chạy DROP INDEX trong một transaction rồi ROLLBACK,
# nên index luôn còn nguyên sau khi đo. Mỗi query chạy 2 lần, lấy lần thứ hai (cache ấm).
# =============================================================================
set -euo pipefail
export MSYS_NO_PATHCONV=1   # Git Bash trên Windows: không đổi đường dẫn trong docker exec

cd "$(dirname "$0")"
CONTAINER=${BENCH_CONTAINER:-mp-postgres}
SOURCE_DB=${BENCH_SOURCE_DB:-music_platform}
DB=${BENCH_DB:-music_platform_idx}
psql_db() { docker exec -i "$CONTAINER" psql -U music -v ON_ERROR_STOP=1 "$@"; }

setup() {
    echo "== Dựng $DB từ bản sao của $SOURCE_DB"
    psql_db -d postgres -qc "DROP DATABASE IF EXISTS $DB"
    psql_db -d postgres -qc "CREATE DATABASE $DB"
    docker exec "$CONTAINER" sh -c "pg_dump -U music -d $SOURCE_DB --no-owner | psql -q -U music -d $DB" >/dev/null
    psql_db -d "$DB" < 01_setup.sql
}

# measure "<nhãn>" "<câu lệnh bỏ index, có thể rỗng>" "<query>"
measure() {
    local label=$1 drop=$2 query=$3 out second ms buffers scans
    out=$(psql_db -d "$DB" -At <<SQL
BEGIN;
$drop
EXPLAIN (ANALYZE, COSTS OFF) $query;
\echo @@@
EXPLAIN (ANALYZE, COSTS OFF, BUFFERS) $query;
ROLLBACK;
SQL
)
    second=$(printf '%s\n' "$out" | sed -n '/@@@/,$p')
    ms=$(printf '%s\n' "$second" | grep "Execution Time" | grep -oE "[0-9.]+ ms")
    buffers=$(printf '%s\n' "$second" | grep -m1 "Buffers:" | grep -oE "hit=[0-9]+( read=[0-9]+)?" || true)
    scans=$(printf '%s\n' "$second" \
        | grep -oE "(Parallel )?(Seq Scan|Index Only Scan|Index Scan Backward|Index Scan|Bitmap Index Scan)( using [a-z_0-9]+)? on [a-z_0-9]+" \
        | grep -E "on (play|idx_play_[a-z]+|play_pkey)$" | sort -u | paste -sd ',' - || true)
    printf '| %-40s | %10s | %-22s | %s |\n' "$label" "$ms" "$buffers" "$scans"
}

header() { printf '\n### %s\n\n| %-40s | %10s | %-22s | %s |\n|---|---:|---|---|\n' "$1" "Kịch bản" "Thời gian" "Buffers" "Cách đọc bảng play"; }

measure_all() {
    local one_song_artist big_artist sample_user
    one_song_artist=$(psql_db -d "$DB" -Atc "SELECT sa.artist_id FROM song_artist sa JOIN song s USING (song_id) WHERE s.removed_by IS NULL GROUP BY sa.artist_id HAVING count(*) = 1 ORDER BY sa.artist_id LIMIT 1")
    big_artist=$(psql_db -d "$DB" -Atc "SELECT sa.artist_id FROM song_artist sa JOIN song s USING (song_id) WHERE s.removed_by IS NULL GROUP BY sa.artist_id ORDER BY count(*) DESC, sa.artist_id LIMIT 1")
    sample_user=$(psql_db -d "$DB" -Atc "SELECT user_id FROM app_user WHERE username = 'bench_777'")
    psql_db -d "$DB" -Atc "SELECT 'DB ' || current_database() || ': ' || count(*) || ' plays, bảng ' || pg_size_pretty(pg_relation_size('play')) || ', index ' || pg_size_pretty(pg_indexes_size('play')) FROM play"
    echo "Artist 1 bài: $one_song_artist · artist nhiều bài nhất: $big_artist · user mẫu: $sample_user"

    local no_time="DROP INDEX idx_play_started; DROP INDEX idx_play_song;"

    # Q1 — AdminStatsRepository.getStreamsPerDay (dashboard admin, 7 ngày)
    local q1="SELECT TO_CHAR(started_time, 'YYYY-MM-DD') AS date, COUNT(*) AS streams FROM play
              WHERE second_listened >= 15 AND started_time >= now()::date - 7 AND started_time < now()::date + 1
              GROUP BY 1 ORDER BY 1"
    header "Q1 · Admin: stream theo ngày, 7 ngày (AdminStatsRepository.getStreamsPerDay)"
    measure "có đủ index" "" "$q1"
    measure "bỏ idx_play_started" "DROP INDEX idx_play_started;" "$q1"
    measure "bỏ idx_play_started + idx_play_song" "$no_time" "$q1"

    # Q2 — ChartQueryRepository.querySongChartData, khoảng 1 ngày
    local q2="SELECT p.song_id, COUNT(*) AS total_stream, COUNT(DISTINCT p.user_id) AS distinct_listener,
                     SUM(p.second_listened) AS total_listening_time, MAX(p.started_time) AS reached_time
              FROM play p JOIN song s ON p.song_id = s.song_id
              WHERE p.second_listened >= 15 AND p.started_time >= now()::date - 1 AND p.started_time < now()::date
                AND s.removed_by IS NULL
              GROUP BY p.song_id ORDER BY total_stream DESC, distinct_listener DESC, reached_time ASC, p.song_id ASC LIMIT 10"
    header "Q2 · Chart bài hát, khoảng 1 ngày (ChartQueryRepository.querySongChartData)"
    measure "có đủ index" "" "$q2"
    measure "bỏ idx_play_started" "DROP INDEX idx_play_started;" "$q2"
    measure "bỏ idx_play_started + idx_play_song" "$no_time" "$q2"

    # Q2m — cùng query, khoảng 30 ngày: lọc ra nhiều dòng thì index ít tác dụng
    local q2m=${q2//"now()::date - 1"/"now()::date - 30"}
    header "Q2m · Chart bài hát, khoảng 30 ngày (cùng query)"
    measure "có đủ index" "" "$q2m"
    measure "bỏ idx_play_started + idx_play_song" "$no_time" "$q2m"

    # Q3 — ListenerStatsRepository.findHistory (trang đầu lịch sử nghe, 90 ngày)
    local q3="SELECT p.started_time, p.second_listened, p.song_id FROM play p
              WHERE p.user_id = $sample_user AND p.started_time >= now() - interval '90 days' AND p.started_time < now()
              ORDER BY p.started_time DESC LIMIT 20 OFFSET 0"
    header "Q3 · Lịch sử nghe của một user (ListenerStatsRepository.findHistory)"
    measure "có đủ index" "" "$q3"
    measure "bỏ idx_play_user (còn PK)" "DROP INDEX idx_play_user;" "$q3"
    measure "bỏ idx_play_user + PK" "DROP INDEX idx_play_user; ALTER TABLE play DROP CONSTRAINT play_pkey;" "$q3"

    # Q4 — ArtistStatsRepository.countTotalStreams
    artist_q() { echo "SELECT COUNT(*) FROM play p JOIN song_artist sa ON p.song_id = sa.song_id JOIN song s ON p.song_id = s.song_id
                       WHERE sa.artist_id = $1 AND p.second_listened >= 15
                         AND p.started_time >= now() - interval '$2 days' AND p.started_time < now() AND s.removed_by IS NULL"; }
    header "Q4 · Artist analytics: tổng stream (ArtistStatsRepository.countTotalStreams)"
    measure "artist 1 bài, 30 ngày · có đủ index" "" "$(artist_q "$one_song_artist" 30)"
    measure "artist 1 bài, 30 ngày · bỏ idx_play_song" "DROP INDEX idx_play_song;" "$(artist_q "$one_song_artist" 30)"
    measure "artist 1 bài, 365 ngày · có đủ index" "" "$(artist_q "$one_song_artist" 365)"
    measure "artist 1 bài, 365 ngày · bỏ idx_play_song" "DROP INDEX idx_play_song;" "$(artist_q "$one_song_artist" 365)"
    measure "artist nhiều bài, 365 ngày · có đủ index" "" "$(artist_q "$big_artist" 365)"
    measure "artist nhiều bài, 365 ngày · bỏ idx_play_song" "DROP INDEX idx_play_song;" "$(artist_q "$big_artist" 365)"

    # Chi phí ghi: chèn 200.000 lượt nghe có/không 3 index phụ (rollback sau khi đo)
    printf '\n### Chi phí ghi: chèn 200.000 lượt nghe\n\n'
    local mode drop t
    for mode in "có 3 index phụ" "không index phụ"; do
        drop=""
        [ "$mode" = "không index phụ" ] && drop="DROP INDEX idx_play_started; DROP INDEX idx_play_song; DROP INDEX idx_play_user;"
        t=$(psql_db -d "$DB" -At <<SQL | grep "^Time" | tail -1
BEGIN;
$drop
\timing on
INSERT INTO play (user_id, song_id, started_time, second_listened)
SELECT $sample_user, (SELECT min(song_id) FROM song), now()::timestamp + g * interval '1 second', 20
FROM generate_series(1, 200000) g;
\timing off
ROLLBACK;
SQL
)
        echo "- $mode: ${t#Time: }"
    done

    printf '\n### Kích thước\n\n'
    psql_db -d "$DB" -c "SELECT indexrelname AS index, pg_size_pretty(pg_relation_size(indexrelid)) AS size
                         FROM pg_stat_user_indexes WHERE relname = 'play'
                         UNION ALL SELECT 'bảng play (heap)', pg_size_pretty(pg_relation_size('play'))"
}

case "${1:-all}" in
    setup)   setup ;;
    measure) measure_all ;;
    all)     setup; measure_all ;;
    *)       echo "usage: $0 [setup|measure|all]" >&2; exit 2 ;;
esac
