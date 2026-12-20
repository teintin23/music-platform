// Owner: [Hoàng Anh] — docs/api/auth.md
import { http } from "@/services/http";
import type { AuthResponse, LoginRequest, RegisterRequest } from "@/types/auth";

export const authService = {
  register: (body: RegisterRequest) =>
    http<AuthResponse>("/auth/register", { method: "POST", body: JSON.stringify(body) }),
  login: (body: LoginRequest) =>
    http<AuthResponse>("/auth/login", { method: "POST", body: JSON.stringify(body) }),
  logout: () => http<void>("/auth/logout", { method: "POST" }),
};
