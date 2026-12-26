"use client";
// Owner: [Hoàng Anh] — tab điều hướng trong khu /admin.
import { usePathname } from "next/navigation";
import { Pill } from "@/components/ui/Pill";

const LINKS = [
  { href: "/admin", label: "Tổng quan" },
  { href: "/admin/dashboard", label: "Bảng điều khiển" },
  { href: "/admin/catalog", label: "Kiểm duyệt" },
  { href: "/admin/genres", label: "Genre" },
];

export function AdminNav() {
  const pathname = usePathname();
  return (
    <nav aria-label="Quản trị" className="mb-6 flex gap-2 overflow-x-auto [scrollbar-width:none]">
      {LINKS.map((l) => (
        <Pill key={l.href} href={l.href}
              active={l.href === "/admin" ? pathname === "/admin" : pathname.startsWith(l.href)}>
          {l.label}
        </Pill>
      ))}
    </nav>
  );
}
