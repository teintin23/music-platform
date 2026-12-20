// [SHARED] UI kit — nhãn nhỏ (vd "SUNDAY VIBES", "NEW") với nền gradient tím mờ (§2).
import { cn } from "@/lib/cn";

export function Badge({ className, ...rest }: React.HTMLAttributes<HTMLSpanElement>) {
  return (
    <span
      {...rest}
      className={cn(
        "inline-flex items-center rounded-md border border-line bg-badge px-2 py-0.5",
        "text-[11px] font-semibold tracking-[0.08em] text-indigo-200 uppercase",
        className,
      )}
    />
  );
}
