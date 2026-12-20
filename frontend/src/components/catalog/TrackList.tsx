// Owner: [Linh] — danh sách bài; cả danh sách là queue khi bấm một bài. Mỗi bài có nút Thích (US-08) và Thêm vào playlist (US-07).
import { SongRow } from "@/components/catalog/SongRow";
import { AddToPlaylistButton } from "@/components/library/AddToPlaylistButton";
import { LikeButton } from "@/components/library/LikeButton";
import type { SongSummary } from "@/types/catalog";

export interface TrackListProps {
  songs: SongSummary[];
  /** Số thứ tự của bài đầu tiên (từ 0), dùng khi phân trang */
  startIndex?: number;
}

export function TrackList({ songs, startIndex = 0 }: TrackListProps) {
  return (
    <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
      {songs.map((s, i) => (
        <SongRow key={s.id} song={s} index={startIndex + i} queue={songs}
                 actions={<><LikeButton songId={s.id} /><AddToPlaylistButton songId={s.id} /></>} />
      ))}
    </div>
  );
}
