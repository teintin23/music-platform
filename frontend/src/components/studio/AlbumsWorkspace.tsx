"use client";
// Owner: [Linh] — /studio/albums
import { useState } from "react";
import { Disc3, Pencil, Plus } from "lucide-react";
import { Button } from "@/components/ui/Button";
import { EmptyState } from "@/components/ui/EmptyState";
import { IconButton } from "@/components/ui/IconButton";
import { AlbumCard } from "@/components/catalog/AlbumCard";
import { CardGrid } from "@/components/catalog/CardGrid";
import { QueryView } from "@/components/catalog/QueryView";
import { CardGridSkeleton } from "@/components/catalog/Skeletons";
import { AlbumForm } from "@/components/studio/AlbumForm";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { studioService } from "@/services/studio.service";
import type { AlbumSummary } from "@/types/catalog";

export function AlbumsWorkspace() {
  const query = useCatalogQuery("my-albums", studioService.albums);
  const [form, setForm] = useState<{ album?: AlbumSummary } | null>(null);
  return (
    <section className="flex flex-col gap-4">
      <div className="flex items-center justify-between gap-4">
        <h1 className="text-lg font-semibold tracking-[-0.01em] text-ink md:text-xl">Album của tôi</h1>
        <Button size="sm" onClick={() => setForm({})}>
          <Plus aria-hidden className="h-4 w-4" strokeWidth={1.75} /> Tạo album
        </Button>
      </div>
      <QueryView query={query} loading={<CardGridSkeleton />}>
        {(albums) => albums.length === 0
          ? <EmptyState icon={Disc3} title="Bạn chưa có album nào" description="Tạo album rồi chọn album đó khi đăng hoặc sửa bài hát." />
          : (
            <CardGrid>
              {albums.map((a) => (
                <div key={a.id} className="relative">
                  <AlbumCard album={a} />
                  <IconButton aria-label={`Sửa ${a.title}`} variant="surface" className="absolute top-5 right-5" onClick={() => setForm({ album: a })}>
                    <Pencil className="h-4 w-4" strokeWidth={1.75} />
                  </IconButton>
                </div>
              ))}
            </CardGrid>
          )}
      </QueryView>
      {form && (
        <AlbumForm key={form.album?.id ?? "new"} album={form.album} onClose={() => setForm(null)}
                   onSaved={() => { setForm(null); query.reload(); }} />
      )}
    </section>
  );
}
