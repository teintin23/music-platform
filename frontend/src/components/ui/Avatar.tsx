// [SHARED] UI kit — avatar tròn: ảnh hoặc chữ cái đầu; chấm xanh khi online.
import { cn } from "@/lib/cn";

const SIZES = { sm: "h-7 w-7 text-xs", md: "h-8 w-8 text-sm", lg: "h-10 w-10 text-base" };

export interface AvatarProps {
  name: string;
  src?: string | null;
  size?: keyof typeof SIZES;
  online?: boolean;
  className?: string;
}

export function Avatar({ name, src, size = "md", online, className }: AvatarProps) {
  return (
    <span className={cn("relative inline-flex shrink-0", className)}>
      {src ? (
        // eslint-disable-next-line @next/next/no-img-element -- ảnh avatar từ storage
        <img src={src} alt={name} className={cn("rounded-full object-cover", SIZES[size])} />
      ) : (
        <span
          aria-label={name}
          className={cn(
            "flex items-center justify-center rounded-full bg-linear-to-br from-indigo-500 to-violet-600 font-semibold text-white uppercase",
            SIZES[size],
          )}
        >
          {name.charAt(0)}
        </span>
      )}
      {online && (
        <span aria-hidden className="absolute right-0 bottom-0 h-2.5 w-2.5 rounded-full border-2 border-shell bg-online" />
      )}
    </span>
  );
}
