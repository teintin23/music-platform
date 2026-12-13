import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * [Hoàng Anh] Sinh dữ liệu demo từ bộ Deezer (S3-HA-01).
 *
 * Input (local, gitignore — lấy từ Drive nhóm):
 *   deezer_data/json/track_<id>.json, album_<id>.json   metadata do DeezerDownload tải về
 *   uploads/songs/<id>.mp3                               file nhạc preview (~30s)
 *
 * Output (commit vào repo):
 *   database/seed/10_users.sql     tài khoản demo cố định + 1 tài khoản cho mỗi artist Deezer
 *   database/seed/20_catalog.sql   genre, artist, album, song, song_artist, song_genre
 *   deezer_data/songs.csv          bảng tra cứu mp3 -> bài (local, không commit)
 *
 * Chạy từ gốc repo, không cần mạng hay thư viện:
 *   java tools/seed/SeedGenerator.java [jsonDir] [mp3Dir]
 *
 * Khớp database/init.sql (ERD mới):
 *   - app_user.role ('listener' | 'admin'), không còn is_admin
 *   - song.file_url = object key trong bucket S3: songs/<id>.mp3 (đẩy lên bằng service seed-media)
 *   - song.duration = độ dài thật của file mp3 (giây), phải trong 15..30
 *   - song + song_artist + song_genre nằm trong cùng BEGIN/COMMIT (trigger deferred Rule 5, 9)
 *   - không TRUNCATE: seed chỉ chạy một lần trên DB mới (docker compose down -v && up -d)
 */
public class SeedGenerator {

    static final Path ROOT = Path.of(".");
    static final Path OUT_USERS = ROOT.resolve("database/seed/10_users.sql");
    static final Path OUT_CATALOG = ROOT.resolve("database/seed/20_catalog.sql");
    static final Path OUT_CSV = ROOT.resolve("deezer_data/songs.csv");

    static final String PASSWORD = "password123";
    static final String EMAIL_DOMAIN = "musicplatform.local";
    static final String FILE_KEY_PREFIX = "songs/";
    static final int MIN_DURATION = 15, MAX_DURATION = 30;   // Rule 5 / CHECK trên song.duration

    /** Tài khoản demo cố định. Các test và docs tham chiếu theo username/id này: không đổi. */
    record DemoUser(int id, String username, String role, String artistName) {}

    static final List<DemoUser> DEMO_USERS = List.of(
            new DemoUser(1, "admin", "admin", null),
            new DemoUser(2, "mai", "listener", "Mai"),
            new DemoUser(3, "tung", "listener", "Tùng"),
            new DemoUser(4, "minh", "listener", null));

    /** Genre không gắn bài nào: để demo admin xoá genre (Rule 11 chỉ chặn genre đang dùng). */
    static final List<String> EXTRA_GENRES = List.of("Ballad", "Jazz");

    static int nextUserId = DEMO_USERS.size() + 1, nextAlbumId = 1, nextSongId = 1, nextGenreId = 1;

    static final Map<Long, Integer> artistIdByDeezer = new HashMap<>();
    static final Map<Long, Integer> albumIdByDeezer = new HashMap<>();
    static final Map<String, Integer> genreIdByName = new LinkedHashMap<>();
    static final Set<String> usernames = new HashSet<>();
    static final Map<Integer, String> usernameById = new HashMap<>();

    static final StringBuilder users = new StringBuilder();
    static final StringBuilder artists = new StringBuilder();
    static final StringBuilder genres = new StringBuilder();
    static final StringBuilder albums = new StringBuilder();
    static final StringBuilder songs = new StringBuilder();
    static final StringBuilder songArtists = new StringBuilder();
    static final StringBuilder songGenres = new StringBuilder();
    static final StringBuilder csv = new StringBuilder();

    static Path jsonDir, mp3Dir;

    public static void main(String[] args) throws Exception {
        jsonDir = Path.of(args.length > 0 ? args[0] : "deezer_data/json");
        mp3Dir = Path.of(args.length > 1 ? args[1] : "uploads/songs");
        if (!Files.isDirectory(jsonDir) || !Files.isDirectory(mp3Dir)) {
            System.err.println("Khong thay " + jsonDir.toAbsolutePath() + " hoac " + mp3Dir.toAbsolutePath()
                    + " - chay tu goc repo: java tools/seed/SeedGenerator.java [jsonDir] [mp3Dir]");
            System.exit(1);
        }

        for (DemoUser u : DEMO_USERS) {
            usernames.add(u.username());
            usernameById.put(u.id(), u.username());
            users.append(userRow(u.id(), u.username(), u.role()));
            if (u.artistName() != null) {
                artists.append(String.format("    (%d, %s, NULL),\n", u.id(), q(u.artistName())));
            }
        }

        csv.append("song_id,file_url,duration,title,main_artist,artist_username,featured,album,genres,release_date\n");

        List<Path> mp3Files;
        try (Stream<Path> s = Files.list(mp3Dir)) {
            mp3Files = s.filter(p -> p.getFileName().toString().endsWith(".mp3")).sorted().toList();
        }

        int skipped = 0;
        for (Path mp3 : mp3Files) {
            String deezerId = mp3.getFileName().toString().replace(".mp3", "");
            Path trackFile = jsonDir.resolve("track_" + deezerId + ".json");
            if (!Files.exists(trackFile)) {
                System.err.println("  ! thieu " + trackFile.getFileName() + ", bo qua " + mp3.getFileName());
                skipped++;
                continue;
            }
            int duration = Mp3.durationSeconds(mp3);
            if (duration < MIN_DURATION) {
                System.err.println("  ! " + mp3.getFileName() + " chi dai " + duration + "s (< 15s), bo qua");
                skipped++;
                continue;
            }
            addSong(deezerId, Math.min(duration, MAX_DURATION), obj(Json.parse(Files.readString(trackFile))));
        }

        for (String g : EXTRA_GENRES) genreId(g);

        Files.writeString(OUT_USERS, usersSql(), StandardCharsets.UTF_8);
        Files.writeString(OUT_CATALOG, catalogSql(), StandardCharsets.UTF_8);
        Files.writeString(OUT_CSV, "﻿" + csv, StandardCharsets.UTF_8);   // BOM để Excel đọc đúng tiếng Việt

        System.out.printf("XONG: %d bai, %d tai khoan, %d artist Deezer, %d album, %d genre (bo qua %d)\n",
                nextSongId - 1, nextUserId - 1, artistIdByDeezer.size(), albumIdByDeezer.size(),
                genreIdByName.size(), skipped);
        System.out.println("-> " + OUT_USERS + ", " + OUT_CATALOG + ", " + OUT_CSV);
    }

    // ---------------- 1 bài ----------------

    static void addSong(String deezerId, int duration, Map<String, Object> t) throws IOException {
        int songId = nextSongId++;
        String title = cut(str(t.get("title")), 150);

        Map<String, Object> main = obj(t.get("artist"));
        long mainDz = num(main.get("id"));
        int mainId = ensureArtist(main);

        // Featured = contributors khác main (Rule 9: đúng 1 main, featured tuỳ ý)
        List<String> featuredNames = new ArrayList<>();
        List<Integer> featuredIds = new ArrayList<>();
        for (Object o : list(t.get("contributors"))) {
            Map<String, Object> c = obj(o);
            if (num(c.get("id")) == mainDz) continue;
            int id = ensureArtist(c);
            if (id != mainId && !featuredIds.contains(id)) {
                featuredIds.add(id);
                featuredNames.add(str(c.get("name")));
            }
        }

        // Album: chỉ gắn khi là album thật VÀ thuộc main artist (Rule 6, 7); còn lại là single
        Map<String, Object> albumBrief = obj(t.get("album"));
        long albumDz = num(albumBrief.get("id"));
        Map<String, Object> album = readAlbum(albumDz);
        long albumOwner = num(obj(album.get("artist")).get("id"));
        boolean realAlbum = !album.isEmpty() && !"single".equals(str(album.get("record_type"))) && albumOwner == mainDz;

        String albumIdSql = "NULL";
        String albumTitle = "";
        if (realAlbum) {
            albumTitle = str(album.get("title"));
            Integer albumId = albumIdByDeezer.get(albumDz);
            if (albumId == null) {
                albumId = nextAlbumId++;
                albumIdByDeezer.put(albumDz, albumId);
                albums.append(String.format("    (%d, %d, %s, %s),\n",
                        albumId, mainId, q(cut(albumTitle, 150)), q(str(album.get("cover_medium")))));
            }
            albumIdSql = String.valueOf(albumId);
        }

        // Ngày phát hành -> uploaded_time (Rule 10, "Newest releases"); không để ở tương lai
        String release = str(album.get("release_date"));
        if (release.isEmpty()) release = str(t.get("release_date"));
        if (!release.isEmpty() && LocalDate.parse(release).isAfter(LocalDate.now())) release = "";
        String uploaded = release.isEmpty() ? "now()" : q(release + " 12:00:00");

        String cover = str(album.get("cover_medium"));
        if (cover.isEmpty()) cover = str(albumBrief.get("cover_medium"));

        String fileKey = FILE_KEY_PREFIX + deezerId + ".mp3";
        songs.append(String.format("    (%d, %s, %s, %d, %s, %s, %s),\n",
                songId, albumIdSql, q(title), duration, q(fileKey), q(cover), uploaded));

        songArtists.append(String.format("    (%d, %d, 'main'),\n", songId, mainId));
        for (int f : featuredIds) songArtists.append(String.format("    (%d, %d, 'featured'),\n", songId, f));

        // Genre theo album Deezer (Rule 5: ít nhất 1)
        List<String> genreNames = new ArrayList<>();
        for (Object o : list(obj(album.get("genres")).get("data"))) {
            String g = cut(str(obj(o).get("name")), 50);
            if (!g.isEmpty() && !genreNames.contains(g)) genreNames.add(g);
        }
        if (genreNames.isEmpty()) genreNames.add("Other");
        for (String g : genreNames) songGenres.append(String.format("    (%d, %d),\n", songId, genreId(g)));

        csv.append(String.join(",", String.valueOf(songId), fileKey, String.valueOf(duration), c(title),
                c(str(main.get("name"))), c(usernameById.get(mainId)), c(String.join(" / ", featuredNames)),
                c(realAlbum ? albumTitle : "(single)"), c(String.join(" / ", genreNames)), release)).append("\n");
    }

    static int genreId(String name) {
        Integer gid = genreIdByName.get(name);
        if (gid == null) {
            gid = nextGenreId++;
            genreIdByName.put(name, gid);
            genres.append(String.format("    (%d, %s),\n", gid, q(name)));
        }
        return gid;
    }

    // ---------------- Artist = 1 tài khoản listener + 1 artist profile (Rule 4) ----------------

    static int ensureArtist(Map<String, Object> a) {
        long dz = num(a.get("id"));
        Integer id = artistIdByDeezer.get(dz);
        if (id != null) return id;

        id = nextUserId++;
        artistIdByDeezer.put(dz, id);
        String name = str(a.get("name"));

        // Khớp UserValidation: ^[a-zA-Z0-9_.]{3,50}$
        String username = slug(name);
        if (username.isEmpty()) username = "artist";
        if (username.length() < 3) username = username + "_music";
        String base = username;
        for (int i = 2; usernames.contains(username); i++) username = base + i;
        usernames.add(username);
        usernameById.put(id, username);

        users.append(userRow(id, username, "listener"));
        artists.append(String.format("    (%d, %s, %s),\n", id, q(cut(name, 100)), q(str(a.get("picture_medium")))));
        return id;
    }

    static String userRow(int id, String username, String role) {
        return String.format("    (%d, %s, %s, %s),\n", id, q(username), q(username + "@" + EMAIL_DOMAIN), q(role));
    }

    static Map<String, Object> readAlbum(long albumDz) throws IOException {
        Path f = jsonDir.resolve("album_" + albumDz + ".json");
        if (!Files.exists(f)) return new HashMap<>();
        return obj(Json.parse(Files.readString(f)));
    }

    // ---------------- Ghi file SQL ----------------

    static final String GENERATED = "-- SINH TU DONG boi tools/seed/SeedGenerator.java — KHONG sua tay, sua generator roi chay lai:\n"
            + "--   java tools/seed/SeedGenerator.java\n";

    static String usersSql() {
        StringBuilder sql = new StringBuilder();
        sql.append("-- Owner: [Hoàng Anh] — accounts (app_user).\n").append(GENERATED);
        sql.append("-- Mật khẩu mọi tài khoản: ").append(PASSWORD)
                .append("  (BCrypt $2a$, tương thích Spring BCryptPasswordEncoder)\n");
        sql.append("-- Cố định: 1 admin, 2 mai (artist), 3 tung (artist), 4 minh (listener).\n");
        sql.append("-- Từ id ").append(DEMO_USERS.size() + 1)
                .append(": mỗi artist Deezer một tài khoản listener (username xem deezer_data/songs.csv).\n");
        sql.append("CREATE EXTENSION IF NOT EXISTS pgcrypto;\n\n");
        // Băm một lần cho mọi tài khoản demo: nhanh hơn băm từng dòng khi khởi tạo container
        sql.append("INSERT INTO app_user (user_id, username, email, password_hash, role)\n");
        sql.append("SELECT v.user_id, v.username, v.email, pw.hash, v.role\n");
        sql.append("FROM (VALUES\n").append(trimComma(users)).append("\n) AS v(user_id, username, email, role)\n");
        sql.append("CROSS JOIN (SELECT crypt('").append(PASSWORD).append("', gen_salt('bf', 10)) AS hash) AS pw;\n\n");
        sql.append("-- Đẩy sequence qua các id đã chèn tay\n");
        sql.append(setval("app_user", "user_id"));
        return sql.toString();
    }

    static String catalogSql() {
        StringBuilder sql = new StringBuilder();
        sql.append("-- Owner: [Hoàng Anh] (Linh review) — genre, artist, album, song, song_artist, song_genre.\n")
                .append(GENERATED);
        sql.append("-- Nguồn: Deezer preview, ").append(nextSongId - 1).append(" bài. file_url = object key trong bucket S3;\n");
        sql.append("-- file mp3 được đẩy lên bằng: docker compose --profile seed run --rm seed-media\n");
        sql.append("-- Cả file trong MỘT transaction: trigger deferred kiểm tra Rule 5, 9 lúc COMMIT.\n\n");
        sql.append("BEGIN;\n\n");
        insert(sql, "genre (genre_id, genre_name)", genres);
        sql.append("-- Artist profile: id = user_id của chủ tài khoản (10_users.sql). 2 = Mai, 3 = Tùng: chưa có bài, dùng để demo upload.\n");
        insert(sql, "artist (artist_id, artist_name, avatar_url)", artists);
        insert(sql, "album (album_id, artist_id, title, cover_url)", albums);
        insert(sql, "song (song_id, album_id, title, duration, file_url, cover_url, uploaded_time)", songs);
        insert(sql, "song_artist (song_id, artist_id, credit_role)", songArtists);
        insert(sql, "song_genre (song_id, genre_id)", songGenres);
        sql.append("-- Đẩy bộ đếm IDENTITY qua các id đã chèn tay\n");
        for (String[] tc : new String[][]{{"genre", "genre_id"}, {"album", "album_id"}, {"song", "song_id"}}) {
            sql.append(setval(tc[0], tc[1]));
        }
        sql.append("\nCOMMIT;\n");
        return sql.toString();
    }

    static String setval(String table, String column) {
        return String.format("SELECT setval(pg_get_serial_sequence('%s', '%s'), (SELECT max(%s) FROM %s));\n",
                table, column, column, table);
    }

    static void insert(StringBuilder sql, String header, StringBuilder rows) {
        if (rows.isEmpty()) return;
        sql.append("INSERT INTO ").append(header).append(" VALUES\n").append(trimComma(rows)).append(";\n\n");
    }

    static String trimComma(StringBuilder rows) {
        String body = rows.toString().stripTrailing();
        return body.substring(0, body.length() - 1);
    }

    // ---------------- Tiện ích ----------------

    /** "Sơn Tùng M-TP" -> "sontungmtp" */
    static String slug(String s) {
        String n = Normalizer.normalize(s.replace('đ', 'd').replace('Đ', 'D'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "");
        return n.length() > 40 ? n.substring(0, 40) : n;
    }

    static String q(String s) {
        if (s == null || s.isEmpty()) return "NULL";
        return "'" + s.replace("'", "''") + "'";
    }

    static String c(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    static String cut(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> obj(Object o) {
        return o instanceof Map ? (Map<String, Object>) o : new HashMap<>();
    }

    @SuppressWarnings("unchecked")
    static List<Object> list(Object o) {
        return o instanceof List ? (List<Object>) o : new ArrayList<>();
    }

    static String str(Object o) {
        return o == null ? "" : o.toString();
    }

    static long num(Object o) {
        if (o instanceof Number n) return n.longValue();
        try { return Long.parseLong(str(o)); } catch (NumberFormatException e) { return -1; }
    }

    // ---------------- Độ dài MP3: cộng thời lượng từng frame MPEG audio ----------------

    static final class Mp3 {
        private static final int[] BITRATE_V1_L3 = {0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320};
        private static final int[] BITRATE_V2_L3 = {0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160};
        private static final int[] SAMPLE_RATE_V1 = {44100, 48000, 32000};

        /** Số giây (làm tròn) của file MPEG-1/2/2.5 Layer III. */
        static int durationSeconds(Path file) throws IOException {
            byte[] b = Files.readAllBytes(file);
            int i = 0;
            if (b.length > 10 && b[0] == 'I' && b[1] == 'D' && b[2] == '3') {   // bỏ qua thẻ ID3v2
                int size = (b[6] & 0x7F) << 21 | (b[7] & 0x7F) << 14 | (b[8] & 0x7F) << 7 | (b[9] & 0x7F);
                i = 10 + size + ((b[5] & 0x10) != 0 ? 10 : 0);
            }
            double seconds = 0;
            while (i + 4 <= b.length) {
                int b1 = b[i + 1] & 0xFF, b2 = b[i + 2] & 0xFF;
                if ((b[i] & 0xFF) != 0xFF || (b1 & 0xE0) != 0xE0) { i++; continue; }
                int version = (b1 >> 3) & 3;          // 3 = MPEG1, 2 = MPEG2, 0 = MPEG2.5
                int layer = (b1 >> 1) & 3;            // 1 = Layer III
                int bitrateIdx = b2 >> 4, rateIdx = (b2 >> 2) & 3, padding = (b2 >> 1) & 1;
                if (version == 1 || layer != 1 || bitrateIdx == 0 || bitrateIdx == 15 || rateIdx == 3) { i++; continue; }
                boolean v1 = version == 3;
                int bitrate = (v1 ? BITRATE_V1_L3 : BITRATE_V2_L3)[bitrateIdx] * 1000;
                int sampleRate = SAMPLE_RATE_V1[rateIdx] / (v1 ? 1 : version == 2 ? 2 : 4);
                int samples = v1 ? 1152 : 576;
                int frameLength = samples / 8 * bitrate / sampleRate + padding;
                seconds += (double) samples / sampleRate;
                i += frameLength;
            }
            return (int) Math.round(seconds);
        }
    }

    // ---------------- JSON parser tối giản (không cần thư viện) ----------------

    static final class Json {
        private final String s;
        private int i;

        private Json(String s) { this.s = s; }

        static Object parse(String text) {
            Json p = new Json(text);
            p.ws();
            return p.value();
        }

        private Object value() {
            ws();
            char ch = s.charAt(i);
            if (ch == '{') return object();
            if (ch == '[') return array();
            if (ch == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            return number();
        }

        private Map<String, Object> object() {
            Map<String, Object> m = new LinkedHashMap<>();
            i++; ws();
            if (s.charAt(i) == '}') { i++; return m; }
            while (true) {
                ws();
                String key = string();
                ws(); i++;                               // ':'
                m.put(key, value());
                ws();
                if (s.charAt(i++) == '}') return m;      // còn lại là ','
            }
        }

        private List<Object> array() {
            List<Object> l = new ArrayList<>();
            i++; ws();
            if (s.charAt(i) == ']') { i++; return l; }
            while (true) {
                l.add(value());
                ws();
                if (s.charAt(i++) == ']') return l;
            }
        }

        private String string() {
            StringBuilder b = new StringBuilder();
            i++;                                         // '"'
            while (true) {
                char ch = s.charAt(i++);
                if (ch == '"') return b.toString();
                if (ch != '\\') { b.append(ch); continue; }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n' -> b.append('\n');
                    case 't' -> b.append('\t');
                    case 'r' -> b.append('\r');
                    case 'b' -> b.append('\b');
                    case 'f' -> b.append('\f');
                    case 'u' -> { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                    default -> b.append(e);              // \" \\ \/
                }
            }
        }

        private Object number() {
            int start = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            String n = s.substring(start, i);
            if (n.contains(".") || n.contains("e") || n.contains("E")) return Double.parseDouble(n);
            return Long.parseLong(n);
        }

        private void ws() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }
    }
}
