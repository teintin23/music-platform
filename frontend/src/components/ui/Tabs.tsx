"use client";
// [SHARED] UI kit.
import { cn } from "@/lib/cn";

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
    <div role="tablist" className={cn("flex gap-2 overflow-x-auto", className)}>
      {tabs.map((t) => (
        <button
          key={t.id}
          role="tab"
          type="button"
          aria-selected={t.id === value}
          onClick={() => onChange(t.id)}
          className={cn(
            "whitespace-nowrap rounded-full px-4 py-1.5 text-sm font-medium transition-colors",
            t.id === value ? "bg-zinc-100 text-black" : "bg-zinc-800 text-zinc-300 hover:bg-zinc-700",
          )}
        >
          {t.label}
        </button>
      ))}
    </div>
  );
}
