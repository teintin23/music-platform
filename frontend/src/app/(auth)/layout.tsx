// Owner: [Hoàng Anh] — khung trang đăng nhập / đăng ký (không có sidebar, player).
import Link from "next/link";

export default function AuthLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center px-4 py-12">
      <Link href="/" className="mb-8 text-2xl font-bold tracking-tight">
        Music<span className="text-emerald-500">Platform</span>
      </Link>
      <div className="w-full max-w-sm rounded-2xl border border-zinc-800 bg-zinc-900/60 p-6 shadow-xl">
        {children}
      </div>
    </div>
  );
}
