// Owner: [Hoàng Anh] — khớp docs/api/user.md và docs/api/README.md §2.

export type Role = "listener" | "admin";

export interface UserSummary {
  id: number;
  username: string;
}

export interface MeResponse {
  id: number;
  username: string;
  email: string;
  role: Role;
  /** = id nếu đã có artist profile, ngược lại null */
  artistId: number | null;
  createdTime: string;
}

export interface UpdateMeRequest {
  username?: string;
  email?: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}
