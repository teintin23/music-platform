// Owner: [Linh] — khung studio: dùng chung AppShell, chỉ artist vào được.
import { AppShell } from "@/components/layout/AppShell";
import { StudioGate } from "@/components/studio/StudioGate";

export const metadata = { title: "Studio" };

export default function StudioLayout({ children }: { children: React.ReactNode }) {
  return (
    // player: truyền <PlayerBar /> giống app/(main)/layout.tsx khi S1-TA-03 merge
    <AppShell player={null}>
      <StudioGate>{children}</StudioGate>
    </AppShell>
  );
}
