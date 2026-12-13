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
      <h1 className="text-xl font-semibold">Đăng nhập</h1>
      <Input label="Username hoặc email" value={usernameOrEmail}
             onChange={(e) => setUsernameOrEmail(e.target.value)} autoComplete="username" required />
      <Input label="Mật khẩu" type="password" value={password}
             onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required />
      {error && <p role="alert" className="text-sm text-red-400">{error}</p>}
      <Button type="submit" loading={submitting}>Đăng nhập</Button>
      <p className="text-center text-sm text-zinc-400">
        Chưa có tài khoản?{" "}
        <Link href={`/register${next !== "/" ? `?next=${encodeURIComponent(next)}` : ""}`}
              className="text-emerald-400 hover:underline">
          Đăng ký
        </Link>
      </p>
    </form>
  );
}
