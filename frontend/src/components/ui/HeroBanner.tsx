// [SHARED] UI kit — banner lớn đầu trang: nền mờ lấy từ ảnh bìa, badge + tiêu đề + mô tả + nút (§4.3).
import { Artwork } from "@/components/ui/Artwork";
import { Badge } from "@/components/ui/Badge";
import { cn } from "@/lib/cn";

export interface HeroBannerProps {
  badge?: string;
  title: string;
  description?: string;
  imageUrl?: string | null;
  /** Cụm nút: <Button> chính + <Button variant="secondary"> */
  actions?: React.ReactNode;
  className?: string;
}

export function HeroBanner({ badge, title, description, imageUrl, actions, className }: HeroBannerProps) {
  return (
    <section className={cn("relative isolate overflow-hidden rounded-2xl border border-line bg-surface", className)}>
      {/* Nền mesh/blur từ ảnh bìa */}
      <div aria-hidden className="absolute inset-0 -z-10">
        {imageUrl ? (
          // eslint-disable-next-line @next/next/no-img-element -- chỉ làm nền mờ
          <img src={imageUrl} alt="" className="h-full w-full scale-125 object-cover opacity-40 blur-3xl" />
        ) : (
          <div className="h-full w-full bg-linear-to-br from-indigo-500/25 via-violet-600/15 to-transparent" />
        )}
        <div className="absolute inset-0 bg-linear-to-r from-surface via-surface/80 to-surface/30" />
      </div>
      <div className="flex items-center gap-6 p-6 md:p-7">
        <div className="min-w-0 flex-1">
          {badge && <Badge>{badge}</Badge>}
          <h1 className="mt-3 text-[28px] leading-tight font-bold tracking-[-0.02em] text-ink md:text-[32px]">{title}</h1>
          {description && <p className="mt-2 max-w-xl text-sm text-ink-soft">{description}</p>}
          {actions && <div className="mt-5 flex flex-wrap gap-3">{actions}</div>}
        </div>
        <Artwork src={imageUrl} alt={title} seed={title} className="hidden w-32 shrink-0 shadow-2xl sm:block md:w-36" />
      </div>
    </section>
  );
}
