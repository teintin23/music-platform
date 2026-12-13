// [SHARED] UI kit — chỉ sửa qua PR shared:. Quy chuẩn: docs/conventions/design-system.md §5.
import { cn } from "@/lib/cn";

type Variant = "primary" | "secondary" | "ghost" | "danger";
type Size = "sm" | "md" | "lg";

const VARIANTS: Record<Variant, string> = {
  // Nút hành động chính: tím Indigo, bo 8px
  primary: "bg-accent text-white hover:bg-accent-hover active:bg-accent-hover",
  // Nút phụ: nền kính mờ
  secondary: "border border-line bg-white/10 text-ink hover:bg-white/15 active:bg-white/20",
  ghost: "text-ink-soft hover:bg-surface-hover hover:text-ink active:bg-surface-hover",
  danger: "bg-red-500/90 text-white hover:bg-red-500 active:bg-red-600",
};

const SIZES: Record<Size, string> = {
  sm: "h-8 px-3 text-[13px]",
  md: "h-9 px-4 text-sm",
  lg: "h-11 px-5 text-[15px]",
};

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: Variant;
  size?: Size;
  loading?: boolean;
}

export function Button({ variant = "primary", size = "md", loading, disabled, className, children, ...rest }: ButtonProps) {
  return (
    <button
      {...rest}
      disabled={disabled || loading}
      className={cn(
        "inline-flex items-center justify-center gap-2 rounded-lg font-medium whitespace-nowrap",
        "transition-colors duration-200 disabled:cursor-not-allowed disabled:opacity-50",
        "focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent",
        VARIANTS[variant],
        SIZES[size],
        className,
      )}
    >
      {loading && <span className="h-3.5 w-3.5 animate-spin rounded-full border-2 border-current border-t-transparent" />}
      {children}
    </button>
  );
}
