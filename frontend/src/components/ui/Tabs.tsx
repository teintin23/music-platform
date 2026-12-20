"use client";
// [SHARED] UI kit — nhóm filter pill chọn một (vd search: Tất cả / Bài hát / Nghệ sĩ; charts: 7 ngày / Tháng).
import { cn } from "@/lib/cn";
import { pillClass } from "@/components/ui/Pill";

export interface TabItem<T extends string> {
  id: T;
  label: string;
}

export interface TabsProps<T extends string> {
  tabs: TabItem<T>[];
  value: T;
  onChange: (id: T) => void;
  className?: string;
}

export function Tabs<T extends string>({ tabs, value, onChange, className }: TabsProps<T>) {
  return (
    <div role="tablist" className={cn("flex gap-2 overflow-x-auto [scrollbar-width:none]", className)}>
      {tabs.map((t) => (
        <button
          key={t.id}
          role="tab"
          type="button"
          aria-selected={t.id === value}
          onClick={() => onChange(t.id)}
          className={pillClass(t.id === value)}
        >
          {t.label}
        </button>
      ))}
    </div>
  );
}
