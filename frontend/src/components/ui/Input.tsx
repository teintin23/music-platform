// [SHARED] UI kit — ô nhập: nền surface, bo 10px, viền mảnh; focus viền tím.
import { useId } from "react";
import type { LucideIcon } from "lucide-react";
import { cn } from "@/lib/cn";

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string | null;
  hint?: string;
  icon?: LucideIcon;
}

export function Input({ label, error, hint, icon: Icon, id, className, ...rest }: InputProps) {
  const autoId = useId();
  const inputId = id ?? autoId;
  return (
    <div className="flex flex-col gap-1.5">
      {label && <label htmlFor={inputId} className="text-[13px] font-medium text-ink-soft">{label}</label>}
      <div className="relative">
        {Icon && (
          <Icon aria-hidden strokeWidth={1.75}
                className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-ink-muted" />
        )}
        <input
          id={inputId}
          aria-invalid={error ? true : undefined}
          {...rest}
          className={cn(
            "h-10 w-full rounded-[10px] border bg-surface px-3 text-sm text-ink outline-none",
            "placeholder:text-ink-muted transition-colors duration-200",
            "focus:border-accent/70 focus:ring-2 focus:ring-accent/20",
            Icon && "pl-9",
            error ? "border-red-400/70" : "border-line hover:border-white/10",
            className,
          )}
        />
      </div>
      {error ? <p className="text-xs text-danger">{error}</p> : hint && <p className="text-xs text-ink-muted">{hint}</p>}
    </div>
  );
}
