"use client";
// [SHARED] Khung app (design-system §4): sidebar cố định | header sticky + nội dung cuộn | player bar ở đáy.
import { useState } from "react";
import { usePathname } from "next/navigation";
import { Header } from "@/components/layout/Header";
import { MobileDrawer } from "@/components/layout/MobileDrawer";
import { Sidebar } from "@/components/layout/Sidebar";

export function AppShell({ children, player }: { children: React.ReactNode; player?: React.ReactNode }) {
  const pathname = usePathname();
  // Drawer chỉ mở trên đúng trang đã bấm mở → tự đóng khi điều hướng
  const [drawerPath, setDrawerPath] = useState<string | null>(null);
  const drawerOpen = drawerPath === pathname;

  return (
    <div className="flex h-dvh flex-col overflow-hidden bg-canvas">
      <div className="flex min-h-0 flex-1">
        <Sidebar />
        <div className="flex min-w-0 flex-1 flex-col">
          <Header onOpenMenu={() => setDrawerPath(pathname)} />
          <main className="min-h-0 flex-1 overflow-y-auto px-4 py-6 md:px-8">{children}</main>
        </div>
      </div>
      {player}
      <MobileDrawer open={drawerOpen} onClose={() => setDrawerPath(null)} />
    </div>
  );
}
