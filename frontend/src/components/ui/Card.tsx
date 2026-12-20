// [SHARED] UI kit — khối nội dung: nền surface, bo 12px, viền siêu mảnh. interactive = có hover.
import { cn } from "@/lib/cn";

export interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
  interactive?: boolean;
}

export function Card({ interactive, className, ...rest }: CardProps) {
  return (
    <div
      {...rest}
      className={cn(
        "rounded-xl border border-line-soft bg-surface p-4",
        interactive && "cursor-pointer transition-colors duration-200 hover:bg-surface-hover",
        className,
      )}
    />
  );
}
