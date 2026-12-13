// [SHARED] UI kit.
import { useId } from "react";
import { cn } from "@/lib/cn";

export interface InputProps extends React.InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string | null;
  hint?: string;
}

export function Input({ label, error, hint, id, className, ...rest }: InputProps) {
  const autoId = useId();
  const inputId = id ?? autoId;
  return (
    <div className="flex flex-col gap-1 text-sm">
      {label && <label htmlFor={inputId} className="text-zinc-300">{label}</label>}
      <input
        id={inputId}
        aria-invalid={error ? true : undefined}
        {...rest}
        className={cn(
          "rounded-lg border bg-zinc-950 px-3 py-2 text-zinc-100 outline-none placeholder:text-zinc-500 focus:border-emerald-500",
          error ? "border-red-500" : "border-zinc-700",
          className,
        )}
      />
      {error ? <p className="text-xs text-red-400">{error}</p> : hint && <p className="text-xs text-zinc-500">{hint}</p>}
    </div>
  );
}
