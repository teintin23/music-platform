"use client";
// Owner: [Linh] — /studio/songs: form upload + danh sách bài của mình.
import { useState } from "react";
import { SectionHeader } from "@/components/ui/SectionHeader";
import { QueryView } from "@/components/catalog/QueryView";
import { SongListSkeleton } from "@/components/catalog/Skeletons";
import { SongUploadForm } from "@/components/studio/SongUploadForm";
import { StudioSongTable } from "@/components/studio/StudioSongTable";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { studioService } from "@/services/studio.service";

export function SongsWorkspace() {
  const query = useCatalogQuery("my-songs", studioService.songs);
  const [uploads, setUploads] = useState(0);
  return (
    <div className="flex flex-col gap-8">
      <h1 className="sr-only">Bài hát</h1>
      {/* key đổi sau mỗi lần đăng → form trống trở lại */}
      <SongUploadForm key={uploads} onUploaded={() => { setUploads((n) => n + 1); query.reload(); }} />
      <section>
        <SectionHeader title="Bài hát của tôi" />
        <QueryView query={query} loading={<SongListSkeleton rows={4} />}>
          {(songs) => <StudioSongTable songs={songs} onChanged={query.reload} />}
        </QueryView>
      </section>
    </div>
  );
}
