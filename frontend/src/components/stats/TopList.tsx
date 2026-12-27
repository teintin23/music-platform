// Owner: Tuấn Anh
import type { ReactNode } from "react";

interface Item {
  name: string;
  subtitle?: string;
  value: string | number;
  icon?: ReactNode;
}

export function TopList({ title, items }: { title: string; items: Item[] }) {
  if (items.length === 0) {
    return (
      <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
        <h3 className="text-sm font-medium text-zinc-300">{title}</h3>
        <p className="mt-2 text-sm text-zinc-500">Chưa có dữ liệu</p>
      </div>
    );
  }

  return (
    <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
      <h3 className="text-sm font-medium text-zinc-300">{title}</h3>
      <ul className="mt-3 space-y-2">
        {items.map((item, i) => (
          <li key={i} className="flex items-center gap-3">
            <span className="w-6 text-xs text-zinc-500">{i + 1}</span>
            {item.icon && <div className="shrink-0">{item.icon}</div>}
            <div className="min-w-0 flex-1">
              <div className="truncate text-sm text-white">{item.name}</div>
              {item.subtitle && (
                <div className="truncate text-xs text-zinc-500">{item.subtitle}</div>
              )}
            </div>
            <div className="shrink-0 text-sm text-zinc-400">{item.value}</div>
          </li>
        ))}
      </ul>
    </div>
  );
}
