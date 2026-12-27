// Owner: Tuan Anh · Contract: docs/api/chart.md
import { http, HttpError } from "@/services/http";
import type {
  ChartLatestResponse,
  ChartPeriod,
  ChartResponse,
  ChartType,
} from "@/types/chart";

export const chartService = {
  getChart: (type: ChartType, period: ChartPeriod) =>
    http<ChartResponse>(`/charts/${type}?period=${period}`),

  getLatest: () => http<ChartLatestResponse>("/charts/latest"),
};

export function isChartNotFound(error: unknown): boolean {
  return error instanceof HttpError && error.status === 404;
}
