// Owner: [Linh] — ô chọn file, cùng kiểu với ui/Input.
import { useId } from "react";

export interface FileFieldProps {
  label: string;
  accept: string;
  hint?: string;
  error?: string | null;
  onSelect: (file: File | null) => void;
}

export function FileField({ label, accept, hint, error, onSelect }: FileFieldProps) {
  const id = useId();
  return (
    <div className="flex min-w-0 flex-col gap-1.5">
      <label htmlFor={id} className="text-[13px] font-medium text-ink-soft">{label}</label>
      <input
        id={id}
        type="file"
        accept={accept}
        aria-invalid={error ? true : undefined}
        onChange={(e) => onSelect(e.target.files?.[0] ?? null)}
        className="w-full cursor-pointer rounded-[10px] border border-line bg-surface text-[13px] text-ink-soft transition-colors duration-200 file:mr-3 file:h-10 file:cursor-pointer file:border-0 file:bg-surface-hover file:px-4 file:text-[13px] file:font-medium file:text-ink hover:border-white/10 focus-visible:outline-2 focus-visible:outline-accent"
      />
      {error ? <p className="text-xs text-danger">{error}</p> : hint && <p className="text-xs text-ink-muted">{hint}</p>}
    </div>
  );
}
