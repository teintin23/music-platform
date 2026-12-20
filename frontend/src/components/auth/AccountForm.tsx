"use client";
// Owner: [Hoàng Anh] — đổi username/email (docs/api/user.md PATCH /api/users/me) · US-02-AC1, AC2, AC6 · Rule 2

import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Input } from "@/components/ui/Input";
import { useAuth } from "@/hooks/useAuth";
import { HttpError } from "@/services/http";
import { userService } from "@/services/user.service";
import type { MeResponse, UpdateMeRequest } from "@/types/user";

const USERNAME_RE = /^[a-zA-Z0-9_.]{3,50}$/;

export function AccountForm({ user }: { user: MeResponse }) {
  const { refresh } = useAuth();
  const [username, setUsername] = useState(user.username);
  const [email, setEmail] = useState(user.email);
  const [errors, setErrors] = useState<{ username?: string; email?: string; form?: string }>({});
  const [saved, setSaved] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  const body: UpdateMeRequest = {};
  if (username.trim() !== user.username) body.username = username.trim();
  if (email.trim() !== user.email) body.email = email.trim();
  const dirty = Object.keys(body).length > 0;

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setSaved(false);
    const next: typeof errors = {};
    if (body.username !== undefined && !USERNAME_RE.test(body.username)) {
      next.username = "Username 3–50 ký tự, chỉ gồm chữ, số, dấu _ và dấu chấm.";
    }
    if (body.email !== undefined && (body.email.length > 100 || !body.email.includes("@"))) {
      next.email = "Email không hợp lệ.";
    }
    setErrors(next);
    if (Object.keys(next).length > 0 || !dirty) return;

    setSubmitting(true);
    try {
      await userService.updateMe(body);
      await refresh();
      setSaved(true);
    } catch (err) {
      const code = err instanceof HttpError ? err.body?.code : undefined;
      if (code === "USERNAME_TAKEN") setErrors({ username: "Username này đã có người dùng." });
      else if (code === "EMAIL_TAKEN") setErrors({ email: "Email này đã có người dùng." });
      else setErrors({ form: err instanceof Error ? err.message : "Không lưu được thay đổi." });
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Card className="p-5">
      <form onSubmit={onSubmit} className="flex flex-col gap-4" noValidate>
        <div>
          <h2 className="text-base font-semibold tracking-[-0.01em] text-ink">Thông tin tài khoản</h2>
          <p className="mt-1 text-[13px] text-ink-soft">Đổi username hoặc email. Bạn không cần đăng nhập lại.</p>
        </div>
        <Input label="Username" value={username} autoComplete="username" error={errors.username}
               onChange={(e) => { setUsername(e.target.value); setSaved(false); }} />
        <Input label="Email" type="email" value={email} autoComplete="email" error={errors.email}
               onChange={(e) => { setEmail(e.target.value); setSaved(false); }} />
        {errors.form && <p role="alert" className="text-[13px] text-danger">{errors.form}</p>}
        {saved && <p role="status" className="text-[13px] text-ink-soft">Đã lưu thay đổi.</p>}
        <div className="flex justify-end">
          <Button type="submit" loading={submitting} disabled={!dirty}>Lưu thay đổi</Button>
        </div>
      </form>
    </Card>
  );
}
