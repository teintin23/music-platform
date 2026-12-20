"use client";
// Owner: [Linh]
import { ChevronLeft, ChevronRight } from "lucide-react";
import { IconButton } from "@/components/ui/IconButton";

export interface PaginationProps {
  page: number;
  totalPages: number;
  onChange: (page: number) => void;
}

export function Pagination({ page, totalPages, onChange }: PaginationProps) {
  if (totalPages <= 1) return null;
  return (
    <nav aria-label="Phân trang" className="mt-4 flex items-center justify-center gap-3 text-[13px] text-ink-soft tabular-nums">
      <IconButton aria-label="Trang trước" variant="surface" disabled={page === 0} onClick={() => onChange(page - 1)}>
        <ChevronLeft className="h-4 w-4" strokeWidth={1.75} />
      </IconButton>
      Trang {page + 1} / {totalPages}
      <IconButton aria-label="Trang sau" variant="surface" disabled={page >= totalPages - 1} onClick={() => onChange(page + 1)}>
        <ChevronRight className="h-4 w-4" strokeWidth={1.75} />
      </IconButton>
    </nav>
  );
}
