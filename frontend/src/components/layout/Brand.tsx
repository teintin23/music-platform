// [SHARED] Logo Muzique: icon sóng âm tím + tên app (design-system §4.1).
import Link from "next/link";
import { AudioWaveform } from "lucide-react";
import { cn } from "@/lib/cn";

export const APP_NAME = "Muzique";

export function Brand({ className, size = "md" }: { className?: string; size?: "md" | "lg" }) {
  return (
    <Link href="/" aria-label={`${APP_NAME} — Trang chủ`}
          className={cn("inline-flex items-center gap-2 font-semibold tracking-[-0.02em] text-ink", className)}>
      <AudioWaveform aria-hidden strokeWidth={2.25} className={cn("text-accent", size === "lg" ? "h-8 w-8" : "h-6 w-6")} />
      <span className={size === "lg" ? "text-2xl" : "text-lg"}>{APP_NAME}</span>
    </Link>
  );
}
