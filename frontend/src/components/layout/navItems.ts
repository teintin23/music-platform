// [SHARED] Link điều hướng. Mỗi owner chỉ thêm/sửa dòng của mình (xem cột owner).
// Icon: lucide-react, nét 1.75 (docs/conventions/design-system.md §6).
import {
  ChartNoAxesColumn, ChartPie, Heart, House, ListMusic, MicVocal, Search, ShieldCheck, UserRoundCheck,
  type LucideIcon,
} from "lucide-react";
import type { MeResponse } from "@/types/user";

export interface NavItem {
  href: string;
  label: string;
  icon: LucideIcon;
  /** Hiện link khi điều kiện đúng; không có = luôn hiện */
  visible?: (user: MeResponse | null) => boolean;
}

/** Tính năng của listener (gồm cả artist, Rule 1). Admin không phải listener: không có thư viện / thống kê cá nhân. */
const isListener = (u: MeResponse | null) => u?.role === "listener";

export const MAIN_NAV: NavItem[] = [
  { href: "/", label: "Trang chủ", icon: House },                        // Linh
  { href: "/search", label: "Tìm kiếm", icon: Search },                  // Linh
  { href: "/charts", label: "Bảng xếp hạng", icon: ChartNoAxesColumn },  // Tuấn Anh
];

export const LIBRARY_NAV: NavItem[] = [
  { href: "/library", label: "Playlist", icon: ListMusic, visible: isListener },                  // Hoàng Anh
  { href: "/library/liked", label: "Bài đã thích", icon: Heart, visible: isListener },            // Hoàng Anh
  { href: "/library/following", label: "Đang theo dõi", icon: UserRoundCheck, visible: isListener }, // Hoàng Anh
  { href: "/stats", label: "Thống kê", icon: ChartPie, visible: isListener },                     // Tuấn Anh
];

export const WORKSPACE_NAV: NavItem[] = [
  { href: "/studio", label: "Studio", icon: MicVocal, visible: isListener }, // Linh: listener chưa là artist vào đây để "Trở thành artist"
  { href: "/admin", label: "Quản trị", icon: ShieldCheck, visible: (u) => u?.role === "admin" }, // Hoàng Anh
];

export const NAV_SECTIONS: { title: string; items: NavItem[] }[] = [
  { title: "Khám phá", items: MAIN_NAV },
  { title: "Thư viện", items: LIBRARY_NAV },
  { title: "Không gian làm việc", items: WORKSPACE_NAV },
];

export function isActive(pathname: string, href: string): boolean {
  if (href === "/") return pathname === "/";
  if (href === "/library") return pathname === "/library";
  return pathname === href || pathname.startsWith(`${href}/`);
}
