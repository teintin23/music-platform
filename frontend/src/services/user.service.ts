// Owner: [Hoàng Anh] — docs/api/user.md
import { http } from "@/services/http";
import type { ChangePasswordRequest, MeResponse, UpdateMeRequest } from "@/types/user";

export const userService = {
  me: () => http<MeResponse>("/users/me"),
  updateMe: (body: UpdateMeRequest) =>
    http<MeResponse>("/users/me", { method: "PATCH", body: JSON.stringify(body) }),
  changePassword: (body: ChangePasswordRequest) =>
    http<void>("/users/me/password", { method: "PUT", body: JSON.stringify(body) }),
};
