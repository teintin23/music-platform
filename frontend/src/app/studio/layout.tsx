// Owner: [Linh] — khung studio: dùng chung AppShell, chỉ artist vào được.
import { AppShell } from "@/components/layout/AppShell";
import { PlayerBar } from "@/components/player/PlayerBar";
import { StudioGate } from "@/components/studio/StudioGate";

export const metadata = { title: "Studio" };

export default function StudioLayout({ children }: { children: React.ReactNode }) {
  return (
    <AppShell player={<PlayerBar />}>
      <StudioGate>{children}</StudioGate>
    </AppShell>
  );
}
