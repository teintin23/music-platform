// [SHARED] App shell cho listener: sidebar + header + nội dung + player bar cố định ở đáy.
// Chỉ sửa qua PR shared:. Link sidebar khai báo trong components/layout/navItems.ts.
// Giao diện theo docs/conventions/design-system.md.
import { AppShell } from "@/components/layout/AppShell";

export default function MainLayout({ children }: { children: React.ReactNode }) {
  return (
    <AppShell
      // TODO(Tuấn Anh, S1-TA-03): player={<PlayerBar />} — thanh h-20 bg-glass backdrop-blur-lg border-t border-line,
      // lưới 3 cột 1fr 2fr 1fr (design-system §4.4)
      player={null}
    >
      {children}
    </AppShell>
  );
}
