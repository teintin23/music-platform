"use client";
// Owner: [Linh] — chọn một album của mình, hoặc để là single (Rule 6, 7).
import { useId } from "react";
import { errorMessage } from "@/components/catalog/errorMessage";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { studioService } from "@/services/studio.service";

export function AlbumSelect({ value, onChange }: { value: number | null; onChange: (albumId: number | null) => void }) {
  const id = useId();
  const query = useCatalogQuery("my-albums", studioService.albums);
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="text-[13px] font-medium text-ink-soft">Album</label>
      <select
        id={id}
        value={value ?? ""}
        disabled={!query.data}
        onChange={(e) => onChange(e.target.value ? Number(e.target.value) : null)}
        className="h-10 w-full rounded-[10px] border border-line bg-surface px-3 text-sm text-ink outline-none transition-colors duration-200 hover:border-white/10 focus:border-accent/70 focus:ring-2 focus:ring-accent/20 disabled:opacity-60"
      >
        <option value="">Không thuộc album (single)</option>
        {query.data?.map((a) => <option key={a.id} value={a.id}>{a.title}</option>)}
      </select>
      {query.error ? <p className="text-xs text-danger">{errorMessage(query.error)}</p> : null}
    </div>
  );
}
