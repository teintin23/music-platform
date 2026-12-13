"use client";
// Owner: [Hoàng Anh] — docs/api/auth.md (POST /api/auth/register). Rules 2, 3.

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { useAuth } from "@/hooks/useAuth";
import { safeNext } from "@/components/auth/safeNext";

export function RegisterForm() {
  const { register } = useAuth();
  const router = useRouter();
  const next = safeNext(useSearchParams().get("next"));
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (password !== confirm) {
      setError("Mật khẩu nhập lại không khớp");
      return;
    }
    setError(null);
    setSubmitting(true);
    try {
      await register({ username: username.trim(), email: email.trim(), password });
      router.replace(next);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Đăng ký thất bại");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form onSubmit={onSubmit} className="flex flex-col gap-4">
      <h1 className="text-xl font-semibold">Tạo tài khoản</h1>
      <Input label="Username" value={username} onChange={(e) => setUsername(e.target.value)}
             pattern="[a-zA-Z0-9_.]{3,50}" hint="3-50 ký tự: chữ, số, dấu _ hoặc ."
             autoComplete="username" required />
      <Input label="Email" type="email" maxLength={100} value={email}
             onChange={(e) => setEmail(e.target.value)} autoComplete="email" required />
      <Input label="Mật khẩu" type="password" minLength={8} maxLength={72} value={password}
             onChange={(e) => setPassword(e.target.value)} hint="Tối thiểu 8 ký tự"
             autoComplete="new-password" required />
      <Input label="Nhập lại mật khẩu" type="password" value={confirm}
             onChange={(e) => setConfirm(e.target.value)} autoComplete="new-password" required />
      {error && <p role="alert" className="text-sm text-red-400">{error}</p>}
      <Button type="submit" loading={submitting}>Đăng ký</Button>
      <p className="text-center text-sm text-zinc-400">
        Đã có tài khoản?{" "}
        <Link href="/login" className="text-emerald-400 hover:underline">Đăng nhập</Link>
      </p>
    </form>
  );
}
