## Owner & phạm vi
- Owner: <!-- Hoàng Anh | Linh | Tuấn Anh -->
- Task: <!-- ID trong docs/sprints/sprint-plan.md, vd S2-HA-01 · lỗi: Fixes #<issue> -->
- Module: <!-- vd: catalog, frontend/studio -->
- Loại: <!-- feat | fix | refactor | test | docs | chore | shared: (sửa file [SHARED]) -->

## Thay đổi
<!-- Làm gì, tại sao. Một hai câu. -->

## Yêu cầu được giao
<!-- docs/spec/srs.md và docs/spec/user-stories.md. Mỗi AC một dòng: PASS / FAIL / UNVERIFIED + bằng chứng (docs/process/sdd-protocol.md §5) -->
- FR: <!-- FR-LIB-03 -->
- Rule: <!-- Rule 16 -->
- AC:
  - [ ] `US-xx-ACn` — PASS · test `TenTest#tenMethod` / các bước kiểm tra thủ công

## Cần người khác làm (nếu có)
<!-- File thuộc vùng người khác cần sửa: file, lý do, đề xuất. KHÔNG tự sửa. -->

## Checklist (AGENTS.md §7)
- [ ] Chỉ sửa file trong vùng của mình (hoặc đây là PR `shared:` riêng)
- [ ] `docs/api/<domain>.md` khớp với code; đổi FR/AC thì SRS và user-stories đã cập nhật
- [ ] Rule liên quan có test (tên method ghi số rule, `@DisplayName` ghi ID tiêu chí)
- [ ] UI theo `docs/conventions/design-system.md` (token màu, `components/ui`, lucide icon, không nền sáng); có ảnh chụp trước/sau
- [ ] `./mvnw test` pass / `npm run lint && npm run build` pass (local) và CI xanh
- [ ] Đổi schema? Đã ghi lệnh reset: `docker compose down -v && docker compose up -d`
- [ ] Đã đánh dấu `[x]` cho task ở `docs/sprints/sprint-plan.md` §6
- [ ] Không có secret, file tạm, log debug
