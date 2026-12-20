// [SHARED] UI kit — ảnh bìa / avatar. Không có ảnh thì hiện nền gradient cố định theo `seed` + icon.
import { Music } from "lucide-react";
import { cn } from "@/lib/cn";

const GRADIENTS = [
  "from-indigo-500/70 to-fuchsia-500/60",
  "from-sky-500/70 to-indigo-600/60",
  "from-violet-600/70 to-rose-500/60",
  "from-emerald-500/60 to-sky-600/60",
  "from-amber-400/60 to-rose-600/60",
  "from-slate-500/60 to-indigo-700/60",
];

function pick(seed: string) {
  let h = 0;
  for (const ch of seed) h = (h * 31 + ch.charCodeAt(0)) >>> 0;
  return GRADIENTS[h % GRADIENTS.length];
}

export interface ArtworkProps {
  src?: string | null;
  alt: string;
  /** Chuỗi cố định (vd tên bài) để chọn màu nền khi không có ảnh */
  seed?: string;
  shape?: "rounded" | "circle";
  className?: string;
}

export function Artwork({ src, alt, seed, shape = "rounded", className }: ArtworkProps) {
  const radius = shape === "circle" ? "rounded-full" : "rounded-lg";
  if (src) {
    return (
      // eslint-disable-next-line @next/next/no-img-element -- ảnh CDN ngoài / presigned URL, không qua next/image
      <img src={src} alt={alt} loading="lazy" className={cn("aspect-square object-cover", radius, className)} />
    );
  }
  return (
    <div
      role="img"
      aria-label={alt}
      className={cn("flex aspect-square items-center justify-center bg-linear-to-br", pick(seed ?? alt), radius, className)}
    >
      <Music aria-hidden strokeWidth={1.75} className="h-1/3 w-1/3 text-white/80" />
    </div>
  );
}
