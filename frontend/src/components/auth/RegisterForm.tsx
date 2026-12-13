"use client";
// Owner: [Hoàng Anh] — docs/api/auth.md (POST /api/auth/register). Rules 2, 3.

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import { useAuth } from "@/hooks/useAuth";
import { safeNext } from "@/components/auth/safeNext";

const USERNAME_PATTERN = "[a-zA-Z0-9_.]{3,50}";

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

  const input =
    "rounded-lg border border-zinc-700 bg-zinc-950 px-3 py-2 outline-none focus:border-emerald-500";

  return (
    <form onSubmit={onSubmit} className="flex flex-col gap-4">
      <h1 className="text-xl font-semibold">Tạo tài khoản</h1>
      <label className="flex flex-col gap-1 text-sm">
        Username
        <input
          className={input}
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          pattern={USERNAME_PATTERN}
          title="3-50 ký tự: chữ, số, dấu _ hoặc ."
          autoComplete="username"
          required
        />
      </label>
      <label className="flex flex-col gap-1 text-sm">
        Email
        <input type="email" maxLength={100} className={input} value={email}
               onChange={(e) => setEmail(e.target.value)} autoComplete="email" required />
      </label>
      <label className="flex flex-col gap-1 text-sm">
        Mật khẩu (tối thiểu 8 ký tự)
        <input type="password" minLength={8} maxLength={72} className={input} value={password}
               onChange={(e) => setPassword(e.target.value)} autoComplete="new-password" required />
      </label>
      <label className="flex flex-col gap-1 text-sm">
        Nhập lại mật khẩu
        <input type="password" className={input} value={confirm}
               onChange={(e) => setConfirm(e.target.value)} autoComplete="new-password" required />
      </label>
      {error && <p role="alert" className="text-sm text-red-400">{error}</p>}
      <button
        type="submit"
        disabled={submitting}
        className="rounded-full bg-emerald-500 py-2 font-semibold text-black hover:bg-emerald-400 disabled:opacity-60"
      >
        {submitting ? "Đang tạo…" : "Đăng ký"}
      </button>
      <p className="text-center text-sm text-zinc-400">
        Đã có tài khoản?{" "}
        <Link href="/login" className="text-emerald-400 hover:underline">Đăng nhập</Link>
      </p>
    </form>
  );
}
