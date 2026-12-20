// Owner: [Hoàng Anh] — chặn route khi chưa đăng nhập (Next.js 16: middleware → proxy).
// Chỉ để điều hướng cho tiện; quyền thật luôn do backend kiểm tra.
import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";

const AUTH_COOKIE = "mp_token";
const PROTECTED = ["/library", "/account", "/studio", "/admin"];
const GUEST_ONLY = ["/login", "/register"];

interface TokenClaims {
  role?: string;
  exp?: number;
}

/** Đọc payload JWT (KHÔNG xác thực chữ ký — chỉ dùng cho điều hướng). */
function readClaims(token: string | undefined): TokenClaims | null {
  if (!token) return null;
  try {
    const payload = token.split(".")[1];
    const json = atob(payload.replace(/-/g, "+").replace(/_/g, "/"));
    const claims = JSON.parse(json) as TokenClaims;
    if (claims.exp && claims.exp * 1000 < Date.now()) return null;
    return claims;
  } catch {
    return null;
  }
}

const matches = (path: string, prefixes: string[]) =>
  prefixes.some((p) => path === p || path.startsWith(`${p}/`));

export function proxy(request: NextRequest) {
  const { pathname, search } = request.nextUrl;
  const claims = readClaims(request.cookies.get(AUTH_COOKIE)?.value);

  if (!claims && matches(pathname, PROTECTED)) {
    const url = new URL("/login", request.url);
    url.searchParams.set("next", pathname + search);
    return NextResponse.redirect(url);
  }
  if (claims && matches(pathname, ["/admin"]) && claims.role !== "admin") {
    return NextResponse.redirect(new URL("/", request.url));
  }
  if (claims && matches(pathname, GUEST_ONLY)) {
    return NextResponse.redirect(new URL("/", request.url));
  }
  return NextResponse.next();
}

export const config = {
  matcher: ["/library/:path*", "/account/:path*", "/studio/:path*", "/admin/:path*", "/login", "/register"],
};
