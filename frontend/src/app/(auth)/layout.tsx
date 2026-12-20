// Owner: [Hoàng Anh] — khung trang đăng nhập / đăng ký (không có sidebar, player).
import { Brand } from "@/components/layout/Brand";

export default function AuthLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="relative isolate flex min-h-dvh flex-col items-center justify-center overflow-hidden bg-canvas px-4 py-12">
      {/* Quầng sáng tím mờ phía sau thẻ */}
      <div aria-hidden className="absolute top-1/4 left-1/2 -z-10 h-[420px] w-[620px] -translate-x-1/2 rounded-full bg-accent/20 blur-[120px]" />
      <Brand size="lg" className="mb-8" />
      <div className="w-full max-w-sm rounded-2xl border border-line bg-shell/80 p-7 shadow-2xl backdrop-blur-lg">
        {children}
      </div>
      <p className="mt-6 text-xs text-ink-muted">Nghe nhạc, tạo playlist, theo dõi nghệ sĩ bạn yêu thích.</p>
    </div>
  );
}
