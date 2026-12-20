"use client";
// Owner: [Hoàng Anh] — contract docs/api/README.md §4: { songId }. US-07-AC4 · Rule 16.

import { useState } from "react";
import { Check, ListPlus, Plus } from "lucide-react";
import { Artwork } from "@/components/ui/Artwork";
import { IconButton } from "@/components/ui/IconButton";
import { Modal } from "@/components/ui/Modal";
import { Spinner } from "@/components/ui/Spinner";
import { CreatePlaylistModal } from "@/components/library/CreatePlaylistModal";
import { libraryError } from "@/components/library/libraryError";
import { useLoginRedirect } from "@/components/library/useLoginRedirect";
import { useAuth } from "@/hooks/useAuth";
import { libraryService } from "@/services/library.service";
import type { PlaylistSummary } from "@/types/library";

export function AddToPlaylistButton({ songId }: { songId: number }) {
  const { user } = useAuth();
  const toLogin = useLoginRedirect();
  const [open, setOpen] = useState(false);

  return (
    <>
      <IconButton aria-label="Thêm vào playlist" onClick={() => (user ? setOpen(true) : toLogin())}>
        <ListPlus className="h-4 w-4" strokeWidth={1.75} />
      </IconButton>
      {open && <PickPlaylist songId={songId} onClose={() => setOpen(false)} />}
    </>
  );
}

type RowState = { kind: "busy" } | { kind: "added" } | { kind: "error"; message: string };

function PickPlaylist({ songId, onClose }: { songId: number; onClose: () => void }) {
  const [playlists, setPlaylists] = useState<PlaylistSummary[] | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [rows, setRows] = useState<Record<number, RowState>>({});
  const [creating, setCreating] = useState(false);
  const [requested, setRequested] = useState(false);

  if (!requested) {
    setRequested(true);
    libraryService.myPlaylists().then(setPlaylists, (err) => setLoadError(libraryError(err)));
  }

  async function add(p: PlaylistSummary) {
    if (rows[p.id]?.kind === "busy" || rows[p.id]?.kind === "added") return;
    setRows((r) => ({ ...r, [p.id]: { kind: "busy" } }));
    try {
      await libraryService.addSong(p.id, songId);
      setRows((r) => ({ ...r, [p.id]: { kind: "added" } }));
    } catch (err) {
      setRows((r) => ({ ...r, [p.id]: { kind: "error", message: libraryError(err) } }));
    }
  }

  return (
    <>
      <Modal open={!creating} onClose={onClose} title="Thêm vào playlist">
        <div className="-mx-2 flex max-h-80 flex-col gap-0.5 overflow-y-auto">
          <button type="button" onClick={() => setCreating(true)}
                  className="flex items-center gap-3 rounded-lg px-2 py-2 text-left text-sm text-ink transition-colors duration-200 hover:bg-surface-hover active:bg-surface-hover">
            <span className="flex h-10 w-10 items-center justify-center rounded-lg bg-surface-hover">
              <Plus aria-hidden className="h-4 w-4" strokeWidth={1.75} />
            </span>
            Playlist mới
          </button>
          {playlists === null && !loadError && <Spinner className="px-2 py-2" />}
          {loadError && <p className="px-2 py-2 text-[13px] text-danger">{loadError}</p>}
          {playlists?.map((p) => {
            const st = rows[p.id];
            return (
              <button key={p.id} type="button" onClick={() => add(p)} disabled={st?.kind === "busy"}
                      className="flex items-center gap-3 rounded-lg px-2 py-2 text-left transition-colors duration-200 hover:bg-surface-hover active:bg-surface-hover">
                <Artwork src={p.coverUrl} alt="" seed={p.name} className="h-10 w-10 shrink-0" />
                <span className="min-w-0 flex-1">
                  <span className="block truncate text-sm text-ink">{p.name}</span>
                  <span className={st?.kind === "error" ? "block text-xs text-danger" : "block text-xs text-ink-muted tabular-nums"}>
                    {st?.kind === "error" ? st.message : st?.kind === "added" ? "Đã thêm" : `${p.songCount} bài`}
                  </span>
                </span>
                {st?.kind === "added" && <Check aria-hidden className="h-4 w-4 text-accent" strokeWidth={1.75} />}
              </button>
            );
          })}
        </div>
      </Modal>
      <CreatePlaylistModal open={creating} onClose={() => setCreating(false)}
                           onCreated={(p) => { setPlaylists((list) => [p, ...(list ?? [])]); void add(p); }} />
    </>
  );
}
