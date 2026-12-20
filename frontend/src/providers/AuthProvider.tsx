"use client";
// Owner: [Hoàng Anh]. useAuth() tự hoạt động không cần Provider; component này chỉ
// kích hoạt việc tải /api/users/me ngay khi app mở. Gắn trong providers/index.tsx (S1-TA-01).

import { useAuth } from "@/hooks/useAuth";

export function AuthProvider({ children }: { children: React.ReactNode }) {
  useAuth();
  return <>{children}</>;
}
