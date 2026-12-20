// Owner: [Hoàng Anh] — khoảng thời gian gửi cho /api/admin/stats (date-time local, không kèm múi giờ).
// Chỉ gọi trong fetcher (chạy ở trình duyệt): Next 16 không cho new Date() lúc prerender.

const p = (x: number) => String(x).padStart(2, "0");

/** "YYYY-MM-DD" theo giờ máy. */
export function isoDay(d: Date) {
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

/** `days` ngày gần nhất, tính cả hôm nay: từ 00:00:00 ngày đầu tới 23:59:59 hôm nay. */
export function lastDays(days: number) {
  const to = new Date();
  const from = new Date(to);
  from.setDate(to.getDate() - (days - 1));
  return { from: `${isoDay(from)}T00:00:00`, to: `${isoDay(to)}T23:59:59` };
}
