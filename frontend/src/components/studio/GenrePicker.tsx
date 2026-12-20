"use client";
// Owner: [Linh] — chọn một hoặc nhiều thể loại (Rule 5).
import { Pill } from "@/components/ui/Pill";
import { Spinner } from "@/components/ui/Spinner";
import { QueryView } from "@/components/catalog/QueryView";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { catalogService } from "@/services/catalog.service";

export function GenrePicker({ value, onChange }: { value: number[]; onChange: (ids: number[]) => void }) {
  const query = useCatalogQuery("genres", catalogService.genres);
  return (
    <fieldset className="flex flex-col gap-1.5">
      <legend className="mb-1.5 text-[13px] font-medium text-ink-soft">Thể loại (chọn ít nhất một)</legend>
      <QueryView query={query} loading={<Spinner />}>
        {(genres) => (
          <div className="flex max-h-40 flex-wrap gap-2 overflow-y-auto">
            {genres.map((g) => {
              const selected = value.includes(g.id);
              return (
                <Pill key={g.id} active={selected}
                      onClick={() => onChange(selected ? value.filter((id) => id !== g.id) : [...value, g.id])}>
                  {g.name}
                </Pill>
              );
            })}
          </div>
        )}
      </QueryView>
    </fieldset>
  );
}
