"use client";
// Owner: [Hoàng Anh] — khách bấm nút cần đăng nhập → /login?next=<trang hiện tại>.
import { usePathname, useRouter } from "next/navigation";

export function useLoginRedirect() {
  const router = useRouter();
  const pathname = usePathname();
  return () => router.push(`/login?next=${encodeURIComponent(pathname)}`);
}
