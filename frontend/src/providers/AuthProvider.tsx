"use client";
// [SHARED] Stub for S1-TA-01 so <Providers> compiles before S1-HA-04.
// Hoàng Anh will replace this file entirely in S1-HA-04.
import { createContext, type ReactNode } from "react";

export const AuthContext = createContext<unknown>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  return <AuthContext.Provider value={null}>{children}</AuthContext.Provider>;
}