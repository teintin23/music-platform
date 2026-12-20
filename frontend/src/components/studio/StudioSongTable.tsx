"use client";
// Owner: [Linh] — US-13-AC5: bài của mình kèm số stream. Chỉ nghệ sĩ chính sửa được (Rule 9).
import { useState } from "react";
import { Music, Pencil } from "lucide-react";
import { Badge } from "@/components/ui/Badge";
import { EmptyState } from "@/components/ui/EmptyState";
import { IconButton } from "@/components/ui/IconButton";
import { SongRow } from "@/components/catalog/SongRow";
import { EditSongDialog } from "@/components/studio/EditSongDialog";
import { useAuth } from "@/hooks/useAuth";
import type { StudioSong } from "@/types/catalog";

export function StudioSongTable({ songs, onChanged }: { songs: StudioSong[]; onChanged: () => void }) {
  const { user } = useAuth();
  const [editing, setEditing] = useState<StudioSong | null>(null);
  if (songs.length === 0) {
    return <EmptyState icon={Music} title="Bạn chưa có bài hát nào" description="Đăng bài đầu tiên bằng form phía trên." />;
  }
  return (
    <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
      {songs.map((song, i) => {
        const isMain = song.artists.some((a) => a.role === "main" && a.id === user?.artistId);
        return (
          <SongRow key={song.id} song={song} index={i} queue={songs} actions={
            <div className="flex items-center justify-end gap-2 sm:w-48">
              <span className="text-[13px] whitespace-nowrap text-ink-muted tabular-nums">
                {song.streamCount.toLocaleString("vi-VN")} lượt
              </span>
              {isMain ? (
                <IconButton aria-label={`Sửa ${song.title}`} onClick={() => setEditing(song)}>
                  <Pencil className="h-4 w-4" strokeWidth={1.75} />
                </IconButton>
              ) : <Badge>Góp mặt</Badge>}
            </div>
          } />
        );
      })}
      {editing && (
        <EditSongDialog key={editing.id} song={editing} onClose={() => setEditing(null)}
                        onSaved={() => { setEditing(null); onChanged(); }} />
      )}
    </div>
  );
}
