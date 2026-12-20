"use client";
// Owner: [Hoàng Anh] — nội dung trang /account (US-02). Proxy đã chặn khách; ở đây chỉ chờ useAuth tải xong.

import Link from "next/link";
import { MicVocal } from "lucide-react";
import { AccountForm } from "@/components/auth/AccountForm";
import { BecomeArtistButton } from "@/components/auth/BecomeArtistButton";
import { ChangePasswordForm } from "@/components/auth/ChangePasswordForm";
import { Badge } from "@/components/ui/Badge";
import { Card } from "@/components/ui/Card";
import { EmptyState } from "@/components/ui/EmptyState";
import { Spinner } from "@/components/ui/Spinner";
import { useAuth } from "@/hooks/useAuth";
import { pillClass } from "@/components/ui/Pill";

export function AccountView() {
  const { user, loading } = useAuth();

  if (loading) return <Spinner />;
  if (!user) {
    return (
      <EmptyState title="Bạn chưa đăng nhập" description="Đăng nhập để quản lý tài khoản."
                  action={<Link href="/login?next=/account" className={pillClass(true)}>Đăng nhập</Link>} />
    );
  }

  const roleLabel = user.role === "admin" ? "Admin" : user.artistId !== null ? "Listener · Artist" : "Listener";

  return (
    <div className="mx-auto flex max-w-2xl flex-col gap-6">
      <div>
        <h1 className="text-[28px] font-bold tracking-[-0.02em] text-ink">Tài khoản</h1>
        <div className="mt-2 flex items-center gap-2 text-[13px] text-ink-soft">
          <Badge>{roleLabel}</Badge>
          <span>Tham gia {new Date(user.createdTime).toLocaleDateString("vi-VN")}</span>
        </div>
      </div>

      {/* key: dựng lại form khi dữ liệu me đổi sau khi lưu */}
      <AccountForm key={`${user.username}|${user.email}`} user={user} />
      <ChangePasswordForm />

      {user.role === "listener" && (
        <Card className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-3">
            <span className="flex h-10 w-10 items-center justify-center rounded-full bg-surface-hover text-ink-soft">
              <MicVocal aria-hidden className="h-[18px] w-[18px]" strokeWidth={1.75} />
            </span>
            <div>
              <p className="text-sm font-medium text-ink">
                {user.artistId !== null ? "Bạn đã là artist" : "Trở thành artist"}
              </p>
              <p className="text-[13px] text-ink-soft">
                {user.artistId !== null
                  ? "Quản lý bài hát và album trong Studio."
                  : "Dùng chính tài khoản này để đăng nhạc của bạn."}
              </p>
            </div>
          </div>
          {user.artistId !== null ? (
            <Link href="/studio"
                  className="inline-flex h-9 items-center justify-center rounded-lg bg-accent px-4 text-sm font-medium text-white transition-colors duration-200 hover:bg-accent-hover active:bg-accent-hover">
              Mở Studio
            </Link>
          ) : (
            <BecomeArtistButton defaultName={user.username} />
          )}
        </Card>
      )}
    </div>
  );
}
