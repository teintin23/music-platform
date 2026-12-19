"use client";
// Owner: [Hoàng Anh] — đổi mật khẩu (docs/api/user.md PUT /api/users/me/password) · US-02-AC3, AC4, AC6 · Rule 3

import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { Input } from "@/components/ui/Input";
import { HttpError } from "@/services/http";
import { userService } from "@/services/user.service";

export function ChangePasswordForm() {
  const [currentPassword, setCurrentPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [errors, setErrors] = useState<{ current?: string; next?: string; confirm?: string; form?: string }>({});
  const [done, setDone] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setDone(false);
    const next: typeof errors = {};
    if (!currentPassword) next.current = "Nhập mật khẩu hiện tại.";
    if (newPassword.length < 8) next.next = "Mật khẩu mới cần ít nhất 8 ký tự.";
    if (confirm !== newPassword) next.confirm = "Mật khẩu nhập lại không khớp.";
    setErrors(next);
    if (Object.keys(next).length > 0) return;

    setSubmitting(true);
    try {
      await userService.changePassword({ currentPassword, newPassword });
      setCurrentPassword("");
      setNewPassword("");
      setConfirm("");
      setDone(true);
    } catch (err) {
      if (err instanceof HttpError && err.body?.code === "BAD_CREDENTIALS") {
        setErrors({ current: "Mật khẩu hiện tại không đúng." });
      } else {
        setErrors({ form: err instanceof Error ? err.message : "Không đổi được mật khẩu." });
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <Card className="p-5">
      <form onSubmit={onSubmit} className="flex flex-col gap-4" noValidate>
        <div>
          <h2 className="text-base font-semibold tracking-[-0.01em] text-ink">Đổi mật khẩu</h2>
          <p className="mt-1 text-[13px] text-ink-soft">Mật khẩu mới cần ít nhất 8 ký tự.</p>
        </div>
        <Input label="Mật khẩu hiện tại" type="password" autoComplete="current-password" value={currentPassword}
               error={errors.current} onChange={(e) => setCurrentPassword(e.target.value)} />
        <Input label="Mật khẩu mới" type="password" autoComplete="new-password" value={newPassword}
               error={errors.next} onChange={(e) => setNewPassword(e.target.value)} />
        <Input label="Nhập lại mật khẩu mới" type="password" autoComplete="new-password" value={confirm}
               error={errors.confirm} onChange={(e) => setConfirm(e.target.value)} />
        {errors.form && <p role="alert" className="text-[13px] text-danger">{errors.form}</p>}
        {done && <p role="status" className="text-[13px] text-ink-soft">Đã đổi mật khẩu.</p>}
        <div className="flex justify-end">
          <Button type="submit" loading={submitting}>Đổi mật khẩu</Button>
        </div>
      </form>
    </Card>
  );
}
