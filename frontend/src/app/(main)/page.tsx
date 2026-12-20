// Owner: [Linh] — Trang chủ: bài mới phát hành, duyệt theo thể loại và nghệ sĩ (spec 4.4, US-05).
import { SectionHeader } from "@/components/ui/SectionHeader";
import { ArtistGrid } from "@/components/catalog/ArtistGrid";
import { GenreChips } from "@/components/catalog/GenreChips";
import { NewestReleases } from "@/components/catalog/NewestReleases";

export default function HomePage() {
  return (
    <div className="flex flex-col gap-8">
      <NewestReleases>
        <GenreChips />
      </NewestReleases>
      <section>
        <SectionHeader title="Nghệ sĩ" href="/artists" />
        <ArtistGrid size={6} paged={false} />
      </section>
    </div>
  );
}
