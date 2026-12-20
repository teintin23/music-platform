"use client";
// Owner: [Linh] — tìm và thêm nghệ sĩ góp mặt (Rule 8, 9).
import { useState } from "react";
import { Search, X } from "lucide-react";
import { Avatar } from "@/components/ui/Avatar";
import { Input } from "@/components/ui/Input";
import { errorMessage } from "@/components/catalog/errorMessage";
import { useDebouncedValue } from "@/components/search/useDebouncedValue";
import { useAuth } from "@/hooks/useAuth";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { searchService } from "@/services/search.service";
import type { ArtistSummary } from "@/types/catalog";

export type FeaturedArtist = Pick<ArtistSummary, "id" | "name">;

export interface FeaturedPickerProps {
  value: FeaturedArtist[];
  onChange: (artists: FeaturedArtist[]) => void;
}

export function FeaturedPicker({ value, onChange }: FeaturedPickerProps) {
  const [text, setText] = useState("");
  const keyword = useDebouncedValue(text.trim());
  return (
    <div className="flex flex-col gap-2">
      <Input label="Nghệ sĩ góp mặt (không bắt buộc)" icon={Search} value={text} maxLength={100}
             placeholder="Tìm theo nghệ danh" onChange={(e) => setText(e.target.value)}
             onKeyDown={(e) => e.key === "Enter" && e.preventDefault()} />
      {keyword && (
        <Matches key={keyword} keyword={keyword} selected={value}
                 onPick={(artist) => { onChange([...value, { id: artist.id, name: artist.name }]); setText(""); }} />
      )}
      {value.length > 0 && (
        <ul className="flex flex-wrap gap-2">
          {value.map((a) => (
            <li key={a.id} className="inline-flex h-8 items-center gap-1.5 rounded-full bg-surface-hover pr-1.5 pl-3 text-[13px] text-ink">
              {a.name}
              <button type="button" aria-label={`Bỏ ${a.name}`} onClick={() => onChange(value.filter((v) => v.id !== a.id))}
                      className="rounded-full p-1 text-ink-soft transition-colors duration-200 hover:bg-surface hover:text-ink">
                <X aria-hidden className="h-3.5 w-3.5" strokeWidth={1.75} />
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

function Matches({ keyword, selected, onPick }: {
  keyword: string; selected: FeaturedArtist[]; onPick: (artist: ArtistSummary) => void;
}) {
  const { user } = useAuth();
  const query = useCatalogQuery(`featured-${keyword}`, () => searchService.search(keyword));
  if (query.error) return <p className="text-xs text-danger">{errorMessage(query.error)}</p>;
  if (!query.data) return <p className="text-xs text-ink-muted">Đang tìm…</p>;
  // Người upload luôn là nghệ sĩ chính nên không chọn làm góp mặt
  const matches = query.data.artists.filter((a) => a.id !== user?.artistId && !selected.some((s) => s.id === a.id));
  if (matches.length === 0) return <p className="text-xs text-ink-muted">Không tìm thấy nghệ sĩ phù hợp.</p>;
  return (
    <ul className="max-h-48 overflow-y-auto rounded-xl border border-line bg-shell p-1">
      {matches.map((a) => (
        <li key={a.id}>
          <button type="button" onClick={() => onPick(a)}
                  className="flex w-full items-center gap-3 rounded-lg px-2 py-1.5 text-left text-sm text-ink transition-colors duration-200 hover:bg-surface-hover">
            <Avatar name={a.name} src={a.avatarUrl} size="sm" />
            <span className="truncate">{a.name}</span>
          </button>
        </li>
      ))}
    </ul>
  );
}
