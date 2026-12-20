// Owner: [Hoàng Anh] — khớp docs/api/auth.md.
import type { MeResponse } from "@/types/user";

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  usernameOrEmail: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  expiresAt: string;
  user: MeResponse;
}
