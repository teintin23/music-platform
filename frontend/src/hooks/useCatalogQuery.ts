"use client";
// Owner: [Linh] — tải dữ liệu cho trang catalog / search / studio.
import { useCallback, useEffect, useEffectEvent, useState } from "react";

export interface CatalogQuery<T> {
  data: T | null;
  error: unknown;
  loading: boolean;
  /** Tải lại; dữ liệu cũ vẫn hiện cho tới khi có dữ liệu mới. */
  reload: () => void;
}

/** Chạy lại fetcher mỗi khi key đổi. Kết quả của key cũ về muộn bị bỏ qua. */
export function useCatalogQuery<T>(key: string, fetcher: () => Promise<T>): CatalogQuery<T> {
  const [version, setVersion] = useState(0);
  const [result, setResult] = useState<{ key: string; data: T | null; error: unknown } | null>(null);
  const run = useEffectEvent(fetcher);

  useEffect(() => {
    let active = true;
    run().then(
      (data) => active && setResult({ key, data, error: null }),
      (error: unknown) => active && setResult({ key, data: null, error }),
    );
    return () => {
      active = false;
    };
  }, [key, version]);

  const reload = useCallback(() => setVersion((v) => v + 1), []);
  const current = result?.key === key ? result : null;
  return { data: current?.data ?? null, error: current?.error ?? null, loading: current === null, reload };
}
