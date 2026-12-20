"use client";
// Owner: [Hoàng Anh] — cột stream theo ngày (US-17-AC2, Rule 26).
// Một chuỗi số liệu → một màu accent, không legend; hover/focus từng cột hiện tooltip; có bảng số liệu.

import { useState } from "react";
import { QueryView } from "@/components/catalog/QueryView";
import { Tabs } from "@/components/ui/Tabs";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { cn } from "@/lib/cn";
import { adminService } from "@/services/admin.service";
import type { DayBucket } from "@/types/stats";

type Range = "7" | "30" | "60";
const RANGES = [
  { id: "7" as const, label: "7 ngày" },
  { id: "30" as const, label: "30 ngày" },
  { id: "60" as const, label: "60 ngày" },
];

/** Ngày theo giờ máy, dạng YYYY-MM-DD. */
function isoDay(d: Date) {
  const p = (x: number) => String(x).padStart(2, "0");
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

function rangeOf(days: number) {
  const to = new Date();
  const from = new Date(to);
  from.setDate(to.getDate() - (days - 1));
  return { from: isoDay(from), to: isoDay(to) };
}

/** "2026-12-20" → "20/12" (không qua Date để khỏi lệch múi giờ). */
const shortDate = (iso: string) => `${iso.slice(8, 10)}/${iso.slice(5, 7)}`;

/** Trần "đẹp" cho trục: 1, 2, 5 × 10^k. */
function niceMax(v: number) {
  if (v <= 0) return 1;
  const p = 10 ** Math.floor(Math.log10(v));
  return ([1, 2, 5, 10].find((m) => m * p >= v) ?? 10) * p;
}

export function StreamsPerDayChart() {
  const [range, setRange] = useState<Range>("30");
  // Tính ngày trong fetcher (chạy ở trình duyệt): Next 16 không cho new Date() lúc prerender.
  const query = useCatalogQuery(`admin:streams:${range}`, () => {
    const { from, to } = rangeOf(Number(range));
    return adminService.streamsPerDay(from, to);
  });
  const days = query.data;

  return (
    <section className="flex flex-col gap-4 rounded-xl border border-line-soft bg-surface p-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-[15px] font-medium text-ink">Stream theo ngày</h2>
          {days && days.length > 0 && (
            <p className="text-xs text-ink-muted">{shortDate(days[0].date)} – {shortDate(days[days.length - 1].date)}</p>
          )}
        </div>
        <Tabs tabs={RANGES} value={range} onChange={setRange} />
      </div>
      <QueryView query={query} loading={<div className="h-[232px] animate-pulse rounded-lg bg-surface-hover/50" />}>
        {(days) => <Bars days={days} />}
      </QueryView>
    </section>
  );
}

function Bars({ days }: { days: DayBucket[] }) {
  const max = niceMax(Math.max(0, ...days.map((d) => d.streams)));
  const total = days.reduce((s, d) => s + d.streams, 0);
  const ticks = [max, max / 2, 0];
  const labelEvery = Math.ceil(days.length / 6);

  return (
    <>
      <p className="text-[13px] text-ink-soft">
        Tổng <span className="font-medium text-ink tabular-nums">{total.toLocaleString("vi-VN")}</span> stream
      </p>
      <div className="grid grid-cols-[auto_minmax(0,1fr)] gap-x-3">
        {/* trục y: 3 mốc, chữ màu phụ */}
        <div className="relative h-48 text-right text-[11px] text-ink-muted tabular-nums">
          {ticks.map((t, i) => (
            <span key={i} className="absolute right-0 -translate-y-1/2" style={{ top: `${(i / 2) * 100}%` }}>
              {t.toLocaleString("vi-VN")}
            </span>
          ))}
        </div>
        <div className="relative h-48">
          {/* lưới ngang mờ */}
          {ticks.map((_, i) => (
            <div key={i} className="absolute inset-x-0 border-t border-line" style={{ top: `${(i / 2) * 100}%` }} />
          ))}
          <ol className="absolute inset-0 flex items-end gap-0.5" aria-label="Stream theo ngày">
            {days.map((d, i) => {
              const pct = (d.streams / max) * 100;
              return (
                <li key={d.date} className="group relative flex h-full min-w-0 flex-1 items-end justify-center outline-none"
                    tabIndex={0} aria-label={`${shortDate(d.date)}: ${d.streams} stream`}>
                  <div className={cn("w-full max-w-6 rounded-t-[4px] bg-accent transition-opacity duration-200",
                                     "group-hover:opacity-80 group-focus-visible:opacity-80")}
                       style={{ height: d.streams > 0 ? `max(${pct}%, 2px)` : 0 }} />
                  <div role="tooltip"
                       className={cn("pointer-events-none absolute bottom-full z-10 mb-1 hidden rounded-lg border border-line bg-shell px-2.5 py-1.5",
                                     "text-xs whitespace-nowrap shadow-lg group-hover:block group-focus-visible:block",
                                     i < days.length / 2 ? "left-0" : "right-0")}>
                    <p className="text-ink-muted">{shortDate(d.date)}</p>
                    <p className="font-medium text-ink tabular-nums">{d.streams.toLocaleString("vi-VN")} stream</p>
                  </div>
                </li>
              );
            })}
          </ol>
        </div>
        <div />
        {/* trục x: khoảng 6 nhãn ngày */}
        <div className="mt-2 flex gap-0.5 text-[11px] text-ink-muted tabular-nums">
          {days.map((d, i) => (
            <span key={d.date} className="min-w-0 flex-1 overflow-visible text-center whitespace-nowrap">
              {i % labelEvery === 0 || i === days.length - 1 ? shortDate(d.date) : ""}
            </span>
          ))}
        </div>
      </div>
      <details className="text-[13px] text-ink-soft">
        <summary className="cursor-pointer select-none hover:text-ink">Xem dạng bảng</summary>
        <div className="mt-2 max-h-64 overflow-y-auto">
          <table className="w-full text-left">
            <thead className="text-xs text-ink-muted">
              <tr><th className="py-1 font-normal">Ngày</th><th className="py-1 text-right font-normal">Stream</th></tr>
            </thead>
            <tbody>
              {days.map((d) => (
                <tr key={d.date}>
                  <td className="py-0.5 tabular-nums">{d.date}</td>
                  <td className="py-0.5 text-right text-ink tabular-nums">{d.streams.toLocaleString("vi-VN")}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </details>
    </>
  );
}
