// [SHARED] Link điều hướng. Mỗi owner chỉ thêm/sửa dòng của mình (xem cột owner).
import type { MeResponse } from "@/types/user";

export interface NavItem {
  href: string;
  label: string;
  icon: string;
  /** Hiện link khi điều kiện đúng; không có = luôn hiện */
  visible?: (user: MeResponse | null) => boolean;
}

/** Tính năng của listener (gồm cả artist, Rule 1). Admin không phải listener: không có thư viện / thống kê cá nhân. */
const isListener = (u: MeResponse | null) => u?.role === "listener";

export const MAIN_NAV: NavItem[] = [
  { href: "/", label: "Trang chủ", icon: "⌂" },                 // Linh
  { href: "/search", label: "Tìm kiếm", icon: "⌕" },            // Linh
  { href: "/charts", label: "Bảng xếp hạng", icon: "▤" },       // Tuấn Anh
];

export const LIBRARY_NAV: NavItem[] = [
  { href: "/library", label: "Playlist", icon: "≡", visible: isListener },               // Hoàng Anh
  { href: "/library/liked", label: "Bài đã thích", icon: "♥", visible: isListener },     // Hoàng Anh
  { href: "/library/following", label: "Đang theo dõi", icon: "☆", visible: isListener },// Hoàng Anh
  { href: "/stats", label: "Thống kê", icon: "◔", visible: isListener },                 // Tuấn Anh
];

export const WORKSPACE_NAV: NavItem[] = [
  { href: "/studio", label: "Studio", icon: "♪", visible: isListener }, // Linh: listener chưa là artist vào đây để "Trở thành artist"
  { href: "/admin", label: "Quản trị", icon: "⚙", visible: (u) => u?.role === "admin" },      // Hoàng Anh
];

export function isActive(pathname: string, href: string): boolean {
  if (href === "/") return pathname === "/";
  if (href === "/library") return pathname === "/library";
  return pathname === href || pathname.startsWith(`${href}/`);
}
