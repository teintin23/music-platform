// Owner: [Linh] — danh sách bài; cả danh sách là queue khi bấm một bài.
import { SongRow } from "@/components/catalog/SongRow";
import type { SongSummary } from "@/types/catalog";

export interface TrackListProps {
  songs: SongSummary[];
  /** Số thứ tự của bài đầu tiên (từ 0), dùng khi phân trang */
  startIndex?: number;
}

export function TrackList({ songs, startIndex = 0 }: TrackListProps) {
  return (
    <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
      {songs.map((s, i) => <SongRow key={s.id} song={s} index={startIndex + i} queue={songs} />)}
    </div>
  );
}
