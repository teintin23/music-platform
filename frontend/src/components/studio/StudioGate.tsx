"use client";
// Owner: [Linh] — chỉ artist vào được workspace; listener thấy form "Trở thành artist". Quyền thật do backend kiểm.
import Link from "next/link";
import { usePathname } from "next/navigation";
import { EmptyState } from "@/components/ui/EmptyState";
import { Pill } from "@/components/ui/Pill";
import { Spinner } from "@/components/ui/Spinner";
import { BecomeArtistForm } from "@/components/studio/BecomeArtistForm";
import { useAuth } from "@/hooks/useAuth";

const TABS = [
  { href: "/studio", label: "Hồ sơ" },
  { href: "/studio/songs", label: "Bài hát" },
  { href: "/studio/albums", label: "Album" },
  { href: "/studio/analytics", label: "Phân tích" }, // trang của Tuấn Anh (S3-TA-01)
];

export function StudioGate({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const { user, loading } = useAuth();
  if (loading) return <Spinner />;
  if (!user) {
    return (
      <EmptyState title="Bạn chưa đăng nhập"
                  action={<Link href={`/login?next=${pathname}`} className="text-[13px] font-medium text-indigo-300 transition-colors duration-200 hover:text-indigo-200">Đăng nhập</Link>} />
    );
  }
  if (user.role === "admin") {
    return <EmptyState title="Studio dành cho nghệ sĩ" description="Tài khoản quản trị không thể trở thành nghệ sĩ." />;
  }
  if (user.artistId === null) return <BecomeArtistForm />;
  return (
    <div className="flex flex-col gap-6">
      <nav aria-label="Studio" className="flex gap-2 overflow-x-auto [scrollbar-width:none]">
        {TABS.map((t) => <Pill key={t.href} href={t.href} active={pathname === t.href}>{t.label}</Pill>)}
      </nav>
      {children}
    </div>
  );
}
