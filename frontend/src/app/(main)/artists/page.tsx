// Owner: [Linh]
import { ArtistGrid } from "@/components/catalog/ArtistGrid";

export const metadata = { title: "Nghệ sĩ" };

export default function ArtistsPage() {
  return (
    <div className="flex flex-col gap-6">
      <h1 className="text-[28px] leading-tight font-bold tracking-[-0.02em] text-ink">Nghệ sĩ</h1>
      <ArtistGrid />
    </div>
  );
}
