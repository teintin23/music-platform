// Owner: [Hoàng Anh] — chỉ cho phép redirect nội bộ (chặn open redirect "//evil.com").
export function safeNext(next: string | null): string {
  if (!next || !next.startsWith("/") || next.startsWith("//")) return "/";
  return next;
}
