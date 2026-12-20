// [SHARED] App shell cho listener: sidebar + header + nội dung + player bar cố định ở đáy.
// Chỉ sửa qua PR shared:. Link sidebar khai báo trong components/layout/navItems.ts.
// Giao diện theo docs/conventions/design-system.md.
import { AppShell } from "@/components/layout/AppShell";
import { PlayerBar } from "@/components/player/PlayerBar";

export default function MainLayout({ children }: { children: React.ReactNode }) {
  return (
    <AppShell
      player={<PlayerBar />}
    >
      {children}
    </AppShell>
  );
}
