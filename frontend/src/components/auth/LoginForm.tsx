"use client";
// Owner: [Hoàng Anh] — docs/api/auth.md (POST /api/auth/login)

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { useAuth } from "@/hooks/useAuth";
import { safeNext } from "@/components/auth/safeNext";

export function LoginForm() {
  const { login } = useAuth();
  const router = useRouter();
  const next = safeNext(useSearchParams().get("next"));
  const [usernameOrEmail, setUsernameOrEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await login({ usernameOrEmail: usernameOrEmail.trim(), password });
      router.replace(next);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Đăng nhập thất bại");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form onSubmit={onSubmit} className="flex flex-col gap-4">
      <div>
        <h1 className="text-xl font-semibold tracking-[-0.01em]">Chào mừng trở lại</h1>
        <p className="mt-1 text-[13px] text-ink-soft">Đăng nhập để tiếp tục nghe nhạc.</p>
      </div>
      <Input label="Username hoặc email" value={usernameOrEmail}
             onChange={(e) => setUsernameOrEmail(e.target.value)} autoComplete="username" required />
      <Input label="Mật khẩu" type="password" value={password}
             onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required />
      {error && <p role="alert" className="rounded-lg border border-red-400/20 bg-red-500/10 px-3 py-2 text-[13px] text-danger">{error}</p>}
      <Button type="submit" size="lg" loading={submitting}>Đăng nhập</Button>
      <p className="text-center text-[13px] text-ink-soft">
        Chưa có tài khoản?{" "}
        <Link href={`/register${next !== "/" ? `?next=${encodeURIComponent(next)}` : ""}`}
              className="font-medium text-indigo-300 transition-colors duration-200 hover:text-indigo-200">
          Đăng ký
        </Link>
      </p>
    </form>
  );
}
