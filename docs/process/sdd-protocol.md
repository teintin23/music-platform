# Giao thức phát triển theo đặc tả (Spec-Driven Development) cho AI agent

> **[SHARED]** Áp dụng dưới [AGENTS.md](../../AGENTS.md) cho mọi thay đổi hành vi, sửa lỗi và refactor. Bắt đầu từ kết quả được yêu cầu; agent tự suy ra tiêu chí chấp nhận (AC), phạm vi và cách kiểm tra.

## 1. Xác định phạm vi

- **Chỉ review** — đọc bằng chứng trong giới hạn người dùng cho phép, báo phát hiện và lỗ hổng. Dừng trước khi sửa.
- **Chỉ lập kế hoạch** — làm bước 2 và 3, rồi dừng. Trả về thay đổi đề xuất, cách kiểm tra và các quyết định còn mở.
- **Thực hiện** — làm đủ các bước. Thay đổi không đổi hành vi (chữ, comment, format) chỉ cần một kết quả mong đợi và một cách kiểm tra trực tiếp.

Ghi chú làm việc để trong task; chỉ sửa tài liệu đặc tả khi thay đổi thật sự cần. Dùng lại ID có sẵn (FR, US-xx-ACn, Rule, task).

## 2. Xác định hành vi mong đợi trước khi sửa code

Tìm yêu cầu trong [SRS](../spec/srs.md), luật trong [business-rules](../spec/business-rules.md), kịch bản trong [user-stories](../spec/user-stories.md), contract trong [`docs/api/`](../api/README.md), quyết định kỹ thuật trong [ADR](../adr/). Đọc entry point, contract, code và test liên quan. Tách bạch hành vi **đang thấy** và hành vi **phải có**.

- **Hành vi mới hoặc thay đổi** — nêu ai cần, vì sao, kết quả nào khác với đặc tả hiện tại. Thay đổi đặc tả/contract đi trước, qua PR `shared:` ([quy trình §7](quy-trinh-du-an.md#7-quản-lý-thay-đổi)), rồi mới code.
- **Sửa lỗi** — chỉ ra rule/AC bị vi phạm và tái hiện lỗi. Dùng cùng một cách kiểm tra trước và sau khi sửa.
- **Refactor** — ghi lại input, output, side effect hiện tại trước khi sửa. Dùng test có sẵn hoặc thêm test đặc tả hành vi (characterization test) nếu thiếu. Không trộn thay đổi rule vào refactor.

Nếu rule thiếu hoặc mâu thuẫn làm thay đổi kết quả: đưa ra **một input cụ thể và các kết quả có thể xảy ra**, hỏi người dùng (hoặc owner của module) và chỉ tạm dừng phần phụ thuộc vào quyết định đó. Lựa chọn kỹ thuật đảo ngược được thì tự quyết theo [conventions](../conventions/backend.md).

## 3. Định nghĩa tiêu chí và cách kiểm tra

Bắt đầu từ AC trong [user-stories](../spec/user-stories.md#cách-viết-và-truy-vết-tiêu-chí) và dùng đúng ID. Hành vi chưa có AC → thêm vào file đó theo quy tắc của nó, trong cùng PR (file [SHARED]: báo người dùng nếu đang ở PR tính năng). Mỗi hành vi bị ảnh hưởng viết một dòng trước khi chọn cách làm:

```text
<FR / Rule> / <US-xx-ACn> | Cho <trạng thái>, khi <hành động>, thì <kết quả quan sát được> | <cách kiểm tra>
```

Bao gồm biên, đường lỗi và những điều **không được xảy ra**. Có đơn vị và ngưỡng (giây, MB, số bản ghi).

Lần theo từng AC từ entry point (controller / page) tới nơi sở hữu rule (service, trigger trong `init.sql`, component). Xác định caller bị ảnh hưởng, dữ liệu lưu, quyền, ranh giới transaction và module khác (chỉ qua `api/`). Chọn cách kiểm tra **sẽ fail nếu rule bị vi phạm**. Đọc các assert đang có trước khi viết test mới.

## 4. Thực hiện và kiểm tra

1. Đọc hướng dẫn theo vùng trong [docs/README.md](../README.md). Làm thay đổi nhỏ nhất kiểm tra được độc lập, chỉ trong vùng của owner (AGENTS.md §3).
2. Chạy kiểm tra đích, rồi test hồi quy liên quan và kiểm tra bắt buộc của repo:
   - Backend: `cd backend && ./mvnw test` (cần `docker compose up -d`; test `@SpringBootTest` dùng PostgreSQL của compose, mỗi test `@Transactional` tự rollback).
   - Frontend: `cd frontend && npm run lint && npm run build`; AC giao diện kiểm tra thủ công trên `npm run dev` và ghi các bước vào PR.
   - Đổi `init.sql` hoặc seed: `docker compose down -v && docker compose up -d` chạy không lỗi.
3. Đọc lại diff theo hai chiều: mỗi thay đổi hành vi ứng với một AC, mỗi AC có bằng chứng trên revision hiện tại.
4. Kiểm tra fail → tìm nguyên nhân, sửa trong phạm vi, chạy lại. Chỉ đổi kết quả mong đợi khi rule cho phép; rule đổi thì xem lại các AC phụ thuộc.

Bàn giao cho agent khác: nêu tài liệu đặc tả, AC được giao, phạm vi file được sửa, quyết định đã chốt, bằng chứng và câu hỏi còn mở. Agent điều phối kiểm tra hành vi xuyên module.

## 5. Báo kết quả

Mỗi AC một trạng thái, gộp các AC chung bằng chứng:

- **PASS** — kiểm tra đã chạy và cho thấy đủ mọi kết quả mong đợi. Dẫn test hoặc các bước và kết quả quan sát được.
- **FAIL** — kết quả trái với AC. Nêu mong đợi, thực tế và cách tái hiện.
- **UNVERIFIED** — thiếu hoặc chưa đủ bằng chứng. Nêu điều chưa biết và cách kiểm tra sẽ giải quyết nó.

Báo số AC pass, kết quả các kiểm tra bắt buộc, rủi ro còn lại. Chỉ báo "xong" khi mọi AC bắt buộc và mọi kiểm tra bắt buộc đều pass. Rule đổi đã được chấp nhận → cập nhật đặc tả và liên kết quyết định, code, test.

## Ví dụ: thêm bài trùng vào playlist

Yêu cầu FR-LIB-03, Rule 16, task S2-HA-01. Playlist P của user U có bài S ở vị trí 1.

- **US-07-AC4** — `POST /api/library/playlists/P/songs { songId: S }` → 409 `SONG_ALREADY_IN_PLAYLIST`; `playlist_song` của P vẫn đúng 1 dòng cho S. Kiểm tra bằng test service + controller có `@DisplayName("US-07-AC4 …")`.
- **US-07-AC2** — user khác gửi cùng request → 403, không đổi dữ liệu. Test controller với `@MockitoBean CurrentUserProvider`.
- Ràng buộc DB (khoá chính `playlist_song(playlist_id, song_id)`) là lớp chặn cuối cùng theo [ADR 0002](../adr/0002-business-rules-in-database.md); service vẫn phải kiểm tra trước để trả đúng mã lỗi thay vì 500.

Test service chạy pass hỗ trợ US-07-AC4. Nếu chưa có test bắn hai request cùng lúc, trường hợp đồng thời vẫn là UNVERIFIED cho tới khi có test chứng minh request thứ hai nhận 409 chứ không phải 500.
