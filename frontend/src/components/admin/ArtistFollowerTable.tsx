"use client";
// Owner: [Hoàng Anh] — follower của mọi artist (US-17-AC4, Rule 20): tổng, mới 7/30 ngày;
// bấm một artist → danh sách follower có phân trang.

import { useState } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { QueryView } from "@/components/catalog/QueryView";
import { Avatar } from "@/components/ui/Avatar";
import { Button } from "@/components/ui/Button";
import { EmptyState } from "@/components/ui/EmptyState";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { adminService } from "@/services/admin.service";
import { HttpError } from "@/services/http";
import type { Page } from "@/types/common";
import type { ArtistSummary } from "@/types/catalog";

const PAGE_SIZE = 10;
const n = (v: number) => v.toLocaleString("vi-VN");

function Pager<T>({ page, data, onPage }: { page: number; data: Page<T>; onPage: (p: number) => void }) {
  if (data.totalPages <= 1) return null;
  return (
    <div className="flex items-center justify-end gap-2 text-[13px] text-ink-soft">
      <span className="tabular-nums">Trang {page + 1}/{data.totalPages}</span>
      <Button variant="ghost" size="sm" aria-label="Trang trước" disabled={page === 0} onClick={() => onPage(page - 1)}>
        <ChevronLeft aria-hidden className="h-4 w-4" strokeWidth={1.75} />
      </Button>
      <Button variant="ghost" size="sm" aria-label="Trang sau" disabled={page + 1 >= data.totalPages} onClick={() => onPage(page + 1)}>
        <ChevronRight aria-hidden className="h-4 w-4" strokeWidth={1.75} />
      </Button>
    </div>
  );
}

export function ArtistFollowerTable() {
  const [page, setPage] = useState(0);
  const [selected, setSelected] = useState<ArtistSummary | null>(null);
  // 404 = backend chưa có endpoint follower (Rule 20) → báo gọn thay vì trang lỗi.
  // Không trả null: QueryView coi data === null là đang tải.
  const query = useCatalogQuery(`admin:artist-followers:${page}`, () =>
    adminService.artistFollowerStats(page, PAGE_SIZE).catch((err: unknown) => {
      if (err instanceof HttpError && err.status === 404) return "unavailable" as const;
      throw err;
    }));

  return (
    <section className="flex flex-col gap-4 rounded-xl border border-line-soft bg-surface p-5">
      <h2 className="text-[15px] font-medium text-ink">Người theo dõi theo nghệ sĩ</h2>
      <QueryView query={query} loading={<Spinner />}>
        {(data) => data === "unavailable" ? (
          <EmptyState title="Chưa có số liệu người theo dõi" description="Máy chủ chưa cung cấp thống kê follower theo nghệ sĩ." />
        ) : data.items.length === 0 ? (
          <EmptyState title="Chưa có nghệ sĩ nào" />
        ) : (
          <>
            <table className="w-full text-left text-[13px]">
              <thead className="text-xs text-ink-muted">
                <tr>
                  <th className="px-2 py-2 font-normal">Nghệ sĩ</th>
                  <th className="px-2 py-2 text-right font-normal">Follower</th>
                  <th className="px-2 py-2 text-right font-normal">Mới 7 ngày</th>
                  <th className="px-2 py-2 text-right font-normal">Mới 30 ngày</th>
                </tr>
              </thead>
              <tbody>
                {data.items.map((row) => (
                  <tr key={row.artist.id} className="transition-colors duration-200 hover:bg-surface-hover">
                    <td className="rounded-l-lg px-2 py-1.5">
                      <button type="button" onClick={() => setSelected(row.artist)}
                              className="flex items-center gap-3 text-left text-ink hover:underline focus-visible:outline-2 focus-visible:outline-accent">
                        <Avatar name={row.artist.name} src={row.artist.avatarUrl} />
                        <span className="truncate">{row.artist.name}</span>
                      </button>
                    </td>
                    <td className="px-2 py-1.5 text-right text-ink tabular-nums">{n(row.followerCount)}</td>
                    <td className="px-2 py-1.5 text-right text-ink-soft tabular-nums">+{n(row.newFollowers7d)}</td>
                    <td className="rounded-r-lg px-2 py-1.5 text-right text-ink-soft tabular-nums">+{n(row.newFollowers30d)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            <Pager page={page} data={data} onPage={setPage} />
          </>
        )}
      </QueryView>
      {selected && <FollowersDialog artist={selected} onClose={() => setSelected(null)} />}
    </section>
  );
}

function FollowersDialog({ artist, onClose }: { artist: ArtistSummary; onClose: () => void }) {
  const [page, setPage] = useState(0);
  const query = useCatalogQuery(`admin:followers:${artist.id}:${page}`,
    () => adminService.artistFollowers(artist.id, page, PAGE_SIZE));

  return (
    <Modal open onClose={onClose} title={`Follower của ${artist.name}`}>
      <QueryView query={query} loading={<Spinner />}>
        {(data) => data.items.length === 0 ? (
          <p className="text-sm text-ink-soft">Chưa có ai theo dõi.</p>
        ) : (
          <div className="flex flex-col gap-3">
            <p className="text-xs text-ink-muted tabular-nums">{n(data.totalItems)} người, mới nhất trước</p>
            <ul className="flex flex-col gap-1">
              {data.items.map((f) => (
                <li key={f.user.id} className="flex items-center justify-between gap-3 rounded-lg px-2 py-1.5 hover:bg-surface-hover">
                  <span className="flex items-center gap-3 text-sm text-ink">
                    <Avatar name={f.user.username} size="sm" /> {f.user.username}
                  </span>
                  <span className="text-xs text-ink-muted tabular-nums">{new Date(f.followedTime).toLocaleDateString("vi-VN")}</span>
                </li>
              ))}
            </ul>
            <Pager page={page} data={data} onPage={setPage} />
          </div>
        )}
      </QueryView>
    </Modal>
  );
}
