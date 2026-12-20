"use client";
// Owner: [Linh] — trạng thái loading / lỗi / 404 dùng chung cho các trang catalog, search, studio.
import Link from "next/link";
import { SearchX } from "lucide-react";
import { Button } from "@/components/ui/Button";
import { EmptyState } from "@/components/ui/EmptyState";
import { errorMessage, isNotFound } from "@/components/catalog/errorMessage";
import type { CatalogQuery } from "@/hooks/useCatalogQuery";

export interface QueryViewProps<T> {
  query: CatalogQuery<T>;
  /** Skeleton hiện khi đang tải */
  loading: React.ReactNode;
  children: (data: T) => React.ReactNode;
}

export function QueryView<T>({ query, loading, children }: QueryViewProps<T>) {
  if (query.error && isNotFound(query.error)) return <NotFoundState />;
  if (query.error) {
    return (
      <EmptyState tone="error" title="Không tải được dữ liệu" description={errorMessage(query.error)}
                  action={<Button variant="secondary" size="sm" onClick={query.reload}>Thử lại</Button>} />
    );
  }
  if (query.loading || query.data === null) return <div role="status" aria-label="Đang tải">{loading}</div>;
  return children(query.data);
}

/** Trang 404 cho artist / album / genre không tồn tại hoặc đã bị gỡ (Rule 28). */
export function NotFoundState() {
  return (
    <EmptyState icon={SearchX} title="404 — Không tìm thấy" description="Nội dung không tồn tại hoặc đã bị gỡ."
                action={<Link href="/" className="text-[13px] font-medium text-indigo-300 transition-colors duration-200 hover:text-indigo-200">Về trang chủ</Link>} />
  );
}
