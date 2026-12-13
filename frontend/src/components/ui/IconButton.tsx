// [SHARED] UI kit — nút tròn chỉ có icon (back/forward, thông báo, like…). Bắt buộc aria-label.
import { cn } from "@/lib/cn";

type Variant = "ghost" | "surface" | "accent";
type Size = "sm" | "md" | "lg";

const VARIANTS: Record<Variant, string> = {
  ghost: "text-ink-soft hover:bg-surface-hover hover:text-ink active:bg-surface-hover",
  surface: "border border-line bg-surface text-ink-soft hover:bg-surface-hover hover:text-ink",
  // Nút Play/Pause chính: tròn, tím
  accent: "bg-accent text-white hover:bg-accent-hover active:scale-95",
};

const SIZES: Record<Size, string> = { sm: "h-8 w-8", md: "h-10 w-10", lg: "h-12 w-12" };

export interface IconButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  "aria-label": string;
  variant?: Variant;
  size?: Size;
}

export function IconButton({ variant = "ghost", size = "sm", className, ...rest }: IconButtonProps) {
  return (
    <button
      type="button"
      {...rest}
      className={cn(
        "inline-flex shrink-0 items-center justify-center rounded-full transition-all duration-200",
        "disabled:cursor-not-allowed disabled:opacity-40",
        "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent",
        VARIANTS[variant],
        SIZES[size],
        className,
      )}
    />
  );
}
