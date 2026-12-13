## Owner & phạm vi
- Owner: <!-- Hoàng Anh | Linh | Tuấn Anh -->
- Module: <!-- vd: catalog, frontend/studio -->
- Loại: <!-- feat | fix | refactor | shared: (sửa file [SHARED]) -->

## Thay đổi
<!-- Làm gì, tại sao. Business rule liên quan: Rule #… -->

## Cần người khác làm (nếu có)
<!-- File thuộc vùng người khác cần sửa: file, lý do, đề xuất. KHÔNG tự sửa. -->

## Checklist (AGENTS.md §7)
- [ ] Chỉ sửa file trong vùng của mình (hoặc đây là PR `shared:` riêng)
- [ ] `docs/api/<domain>.md` khớp với code
- [ ] UI theo `docs/conventions/design-system.md` (token màu, `components/ui`, lucide icon, không nền sáng)
- [ ] `./mvnw test` pass / `npm run lint && npm run build` pass
- [ ] Đổi schema? Đã ghi lệnh reset: `docker compose down -v && docker compose up -d`
- [ ] Không có secret, file tạm, log debug
