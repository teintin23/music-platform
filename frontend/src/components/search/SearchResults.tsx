"use client";
// Owner: [Linh] — US-11: kết quả theo 3 nhóm bài hát, nghệ sĩ, album.
import { useState } from "react";
import { Search, SearchX } from "lucide-react";
import { EmptyState } from "@/components/ui/EmptyState";
import { SectionHeader } from "@/components/ui/SectionHeader";
import { Tabs } from "@/components/ui/Tabs";
import { AlbumCard } from "@/components/catalog/AlbumCard";
import { ArtistCard } from "@/components/catalog/ArtistCard";
import { CardGrid } from "@/components/catalog/CardGrid";
import { QueryView } from "@/components/catalog/QueryView";
import { SongListSkeleton } from "@/components/catalog/Skeletons";
import { TrackList } from "@/components/catalog/TrackList";
import { useCatalogQuery } from "@/hooks/useCatalogQuery";
import { searchService } from "@/services/search.service";

type Group = "all" | "songs" | "artists" | "albums";

const TABS: { id: Group; label: string }[] = [
  { id: "all", label: "Tất cả" },
  { id: "songs", label: "Bài hát" },
  { id: "artists", label: "Nghệ sĩ" },
  { id: "albums", label: "Album" },
];

export function SearchResults({ q }: { q: string }) {
  const [group, setGroup] = useState<Group>("all");
  if (!q) {
    return <EmptyState icon={Search} title="Tìm bài hát, nghệ sĩ, album" description="Nhập từ khoá để bắt đầu." />;
  }
  return (
    <div className="flex flex-col gap-6">
      <Tabs tabs={TABS} value={group} onChange={setGroup} />
      <Results q={q} group={group} />
    </div>
  );
}

function Results({ q, group }: { q: string; group: Group }) {
  const limit = group === "all" ? 10 : 50;
  const query = useCatalogQuery(`search-${limit}-${q}`, () => searchService.search(q, limit));
  const shows = (g: Group, items: unknown[]) => (group === "all" || group === g) && items.length > 0;
  return (
    <QueryView query={query} loading={<SongListSkeleton />}>
      {({ songs, artists, albums }) => {
        const showSongs = shows("songs", songs);
        const showArtists = shows("artists", artists);
        const showAlbums = shows("albums", albums);
        if (!showSongs && !showArtists && !showAlbums) {
          return <EmptyState icon={SearchX} title={`Không có kết quả cho “${q}”`} description="Thử từ khoá khác hoặc chọn nhóm khác." />;
        }
        return (
          <div className="flex flex-col gap-8">
            {showSongs && <section><SectionHeader title="Bài hát" /><TrackList songs={songs} /></section>}
            {showArtists && (
              <section>
                <SectionHeader title="Nghệ sĩ" />
                <CardGrid>{artists.map((a) => <ArtistCard key={a.id} artist={a} />)}</CardGrid>
              </section>
            )}
            {showAlbums && (
              <section>
                <SectionHeader title="Album" />
                <CardGrid>{albums.map((a) => <AlbumCard key={a.id} album={a} />)}</CardGrid>
              </section>
            )}
          </div>
        );
      }}
    </QueryView>
  );
}
