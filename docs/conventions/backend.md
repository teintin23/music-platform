# Backend conventions (Spring Boot 4.2 · Java 21)

> **[SHARED]** Agent: đọc file này trước khi tạo class Java đầu tiên trong phiên làm việc.

## 1. Cấu trúc một module

```
com.musicplatform.<module>/
├── api/            # PUBLIC cho module khác: interface + record DTO. Ít thay đổi, đổi = PR shared:
│   └── dto/
├── controller/     # @RestController, chỉ map HTTP <-> service. Không logic nghiệp vụ.
├── service/        # @Service, @Transactional, business rule. Implement interface trong api/
├── repository/     # Spring Data JPA / native query
├── entity/         # @Entity, chỉ map bảng của module mình
└── dto/            # request/response record riêng của module
```

Đặt tên: `XxxController`, `XxxService`, `XxxRepository`, entity = tên bảng dạng PascalCase (`PlaylistSong`), request `CreateXxxRequest`/`UpdateXxxRequest`, response `XxxResponse`/`XxxSummary`/`XxxDetail` (đúng tên trong `docs/api`).

## 2. Mẫu code

### Entity — tham chiếu module khác bằng ID

```java
@Entity
@Table(name = "playlist_song")
@IdClass(PlaylistSongId.class)
@Getter @Setter @NoArgsConstructor
public class PlaylistSong {
    @Id @Column(name = "playlist_id") private Integer playlistId;
    @Id @Column(name = "song_id")     private Integer songId;      // song thuộc catalog -> chỉ giữ ID, KHÔNG @ManyToOne Song
    @Column(name = "added_time", nullable = false) private LocalDateTime addedTime;
    @Column(nullable = false) private Integer position;
}
```

- Cột identity: `@GeneratedValue(strategy = GenerationType.IDENTITY)`. Kiểu: `INT` → `Integer`, `BIGINT` → `Long`, `TIMESTAMP` → `LocalDateTime`.
- `ddl-auto: validate` — entity phải khớp `database/init.sql` từng cột; sai là app không khởi động.
- Quan hệ trong cùng module được dùng `@ManyToOne(fetch = LAZY)`; xuyên module thì không.

### DTO — record, khớp `docs/api`

```java
public record CreatePlaylistRequest(
        @NotBlank @Size(max = 100) String name,
        Boolean isPublic) {}

public record PlaylistSummary(int id, String name, boolean isPublic, int songCount,
                              String coverUrl, LocalDateTime createdTime, UserSummary owner) {}
```

### Controller

```java
@RestController
@RequestMapping("/api/library/playlists")
@RequiredArgsConstructor
class PlaylistController {
    private final PlaylistService playlistService;
    private final CurrentUserProvider currentUser;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PlaylistSummary create(@Valid @RequestBody CreatePlaylistRequest req) {
        return playlistService.create(currentUser.require().id(), req);
    }
}
```

### Service + lỗi nghiệp vụ

```java
@Service
@RequiredArgsConstructor
class PlaylistService {
    private final PlaylistSongRepository playlistSongs;
    private final CatalogQueryApi catalog;             // gọi chéo module qua api/

    @Transactional
    PlaylistSongItem addSong(int userId, int playlistId, int songId) {
        Playlist p = requireOwned(userId, playlistId);
        SongSummary song = catalog.findSong(songId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Song " + songId + " not found"));
        if (playlistSongs.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new ApiException(ErrorCode.SONG_ALREADY_IN_PLAYLIST);   // Rule 16
        }
        // ...
    }
}
```

- `ApiException(ErrorCode code[, String message])` → `GlobalExceptionHandler` chuyển thành `ErrorResponse` với HTTP status gắn trong `ErrorCode`.
- Không bắt exception rồi nuốt. Không trả `null` cho "không tìm thấy" từ controller.
- Native SQL thống kê: `@Query(nativeQuery = true)` trả interface projection hoặc dùng `JdbcClient`; đặt trong `repository/`.

### Implement interface api/ cho module khác

```java
@Service
@RequiredArgsConstructor
class CatalogQueryService implements CatalogQueryApi { ... }   // class package-private, interface public
```

## 3. Bảo mật

- Lấy user hiện tại: inject `CurrentUserProvider` (security). Không đọc `SecurityContextHolder`, không parse JWT.
- Quyền theo URL prefix đã cấu hình trong `SecurityConfig` (bảng ở AGENTS.md §4). Quyền chi tiết (owner playlist, artist chỉ xem dữ liệu mình) kiểm tra trong service.
- Endpoint public mà vẫn cần biết user (vd `GET /api/library/following/{id}`): `currentUser.find()`.

## 4. Spring Boot 4 lưu ý cho AI agent

- Jackson 3: `ObjectMapper` ở package `tools.jackson.databind` (không phải `com.fasterxml.jackson.databind`); annotation `@JsonProperty`… vẫn ở `com.fasterxml.jackson.annotation`.
- Starter test tách theo module (`spring-boot-starter-webmvc-test`, `-data-jpa-test`, `-security-test`). Import `@WebMvcTest`/`@DataJpaTest` từ jar của starter tương ứng — kiểm tra package trong `~/.m2` thay vì đoán theo Boot 3.
- Không thêm dependency khi chưa có PR `shared:` sửa `pom.xml`.

## 5. Test

- Mỗi business rule mình phụ trách có ít nhất 1 test (tên test ghi số rule): `void addSong_duplicate_returns409_rule16()`.
- Service: unit test với Mockito, mock interface `api/` của module khác.
- Repository/native SQL (chart, stats): `@SpringBootTest` chạy trên PostgreSQL của docker compose, mỗi test `@Transactional` để tự rollback; dữ liệu tạo trong test, không phụ thuộc seed.
- Controller: `@WebMvcTest` + `@MockitoBean CurrentUserProvider`.
- Chạy: `cd backend && ./mvnw test` (cần `docker compose up -d`).
