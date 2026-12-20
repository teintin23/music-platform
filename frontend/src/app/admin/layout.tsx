// Owner: [Hoàng Anh] — khu quản trị. Proxy chuyển non-admin về "/" (US-12-AC1); quyền thật do backend (403).
import { AppShell } from "@/components/layout/AppShell";
import { AdminNav } from "@/components/admin/AdminNav";

export const metadata = { title: { default: "Quản trị", template: "%s · Quản trị · Muzique" } };

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return (
    <AppShell>
      <AdminNav />
      {children}
    </AppShell>
  );
}
