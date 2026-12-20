"use client";
// [SHARED] Composes all app-level providers.
// Owner of this change: Tuan Anh (S1-TA-01). 
import type { ReactNode } from "react";
import { AuthProvider } from "@/providers/AuthProvider"; // Stub do Hoàng Anh làm sau
import { PlayerProvider } from "@/providers/PlayerProvider";

export function Providers({ children }: { children: ReactNode }) {
  return (
    <AuthProvider>
      <PlayerProvider>{children}</PlayerProvider>
    </AuthProvider>
  );
}