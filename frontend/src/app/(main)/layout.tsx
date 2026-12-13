// [SHARED] App shell cho listener: sidebar + header + nội dung + player bar cố định ở đáy.
// Chỉ sửa qua PR shared:. Link sidebar khai báo trong components/layout/navItems.ts.
import { Header } from "@/components/layout/Header";
import { MobileNav, Sidebar } from "@/components/layout/Sidebar";

export default function MainLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex h-screen flex-col overflow-hidden">
      <div className="flex min-h-0 flex-1">
        <Sidebar />
        <div className="flex min-w-0 flex-1 flex-col">
          <Header />
          <MobileNav />
          <main className="flex-1 overflow-y-auto px-4 py-6 md:px-8">{children}</main>
        </div>
      </div>
      {/* TODO(Tuấn Anh, S1-TA-03): thay dòng dưới bằng <PlayerBar /> từ components/player/PlayerBar */}
      <div aria-hidden className="h-0 border-t border-zinc-900" />
    </div>
  );
}
