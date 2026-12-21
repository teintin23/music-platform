// Owner: [Hoàng Anh] — khoảng ngày gửi cho /api/admin/stats (from, to dạng "YYYY-MM-DD", tính cả hai đầu).
// Chỉ gọi trong fetcher (chạy ở trình duyệt): Next 16 không cho new Date() lúc prerender.

const p = (x: number) => String(x).padStart(2, "0");

/** "YYYY-MM-DD" theo giờ máy. */
export function isoDay(d: Date) {
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

/** `days` ngày gần nhất, tính cả hôm nay. */
export function lastDays(days: number) {
  const to = new Date();
  const from = new Date(to);
  from.setDate(to.getDate() - (days - 1));
  return { from: isoDay(from), to: isoDay(to) };
}
