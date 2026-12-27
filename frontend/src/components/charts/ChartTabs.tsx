"use client";

// Owner: Tuan Anh · 3 chart types × 3 periods
import { useEffect, useState } from "react";
import { chartService, isChartNotFound } from "@/services/chart.service";
import type {
  ChartPeriod,
  ChartResponse,
  ChartType,
} from "@/types/chart";
import { ChartTable } from "@/components/charts/ChartTable";

const chartTypes: { value: ChartType; label: string }[] = [
  { value: "song", label: "Bài hát" },
  { value: "artist", label: "Nghệ sĩ" },
  { value: "listener", label: "Người nghe" },
];

const chartPeriods: { value: ChartPeriod; label: string }[] = [
  { value: "last_7_days", label: "7 ngày" },
  { value: "current_month", label: "Tháng này" },
  { value: "all_time", label: "Tất cả" },
];

type FetchState =
  | { status: "loading" }
  | { status: "success"; chart: ChartResponse }
  | { status: "empty" }
  | { status: "error"; message: string };

export function ChartTabs() {
  const [type, setType] = useState<ChartType>("song");
  const [period, setPeriod] = useState<ChartPeriod>("last_7_days");

  const [state, setState] = useState<FetchState>({ status: "loading" });
  
  // Theo dõi dependency gần nhất để reset state trong phase Render
  const [lastFetched, setLastFetched] = useState({ type, period });

  // Reset state synchronously during render when dependencies change.
  // This avoids the "setState in effect" lint error and prevents cascading renders.
  if (lastFetched.type !== type || lastFetched.period !== period) {
    setLastFetched({ type, period });
    setState({ status: "loading" });
  }

  useEffect(() => {
    let active = true;

    chartService
      .getChart(type, period)
      .then((response) => {
        if (active) {
          setState({ status: "success", chart: response });
        }
      })
      .catch((err: unknown) => {
        if (!active) return;

        if (isChartNotFound(err)) {
          setState({ status: "empty" });
        } else {
          setState({
            status: "error",
            message: err instanceof Error ? err.message : "Không thể tải chart",
          });
        }
      });

    return () => {
      active = false;
    };
  }, [type, period]);

  return (
    <section className="space-y-4">
      <div className="flex flex-wrap gap-2">
        {chartTypes.map((item) => (
          <button
            key={item.value}
            type="button"
            onClick={() => setType(item.value)}
            aria-pressed={type === item.value}
            className={
              type === item.value
                ? "rounded-full bg-white px-4 py-1.5 text-sm font-medium text-black"
                : "rounded-full border border-zinc-700 px-4 py-1.5 text-sm text-zinc-300 hover:border-zinc-500"
            }
          >
            {item.label}
          </button>
        ))}
      </div>

      <div className="flex flex-wrap gap-2">
        {chartPeriods.map((item) => (
          <button
            key={item.value}
            type="button"
            onClick={() => setPeriod(item.value)}
            aria-pressed={period === item.value}
            className={
              period === item.value
                ? "rounded-md bg-zinc-800 px-3 py-1 text-sm font-medium text-white"
                : "rounded-md border border-zinc-800 px-3 py-1 text-sm text-zinc-400 hover:border-zinc-600"
            }
          >
            {item.label}
          </button>
        ))}
      </div>

      {state.status === "loading" && (
        <p className="text-sm text-zinc-400">Đang tải chart…</p>
      )}

      {state.status === "error" && (
        <p className="text-sm text-red-400">{state.message}</p>
      )}

      {state.status === "empty" && (
        <p className="text-sm text-zinc-400">
          Chưa có chart cho kỳ này. Chart được hệ thống cập nhật vào 00:00 hằng ngày.
        </p>
      )}

      {state.status === "success" && <ChartTable chart={state.chart} />}
    </section>
  );
}
