// Owner: [Linh]
import { Suspense } from "react";
import { DetailSkeleton } from "@/components/catalog/Skeletons";
import { ArtistView } from "@/components/catalog/ArtistView";

export const metadata = { title: "Nghệ sĩ" };

// AppShell ở (main)/layout.tsx gọi usePathname() ngoài <Suspense>, route động không prerender được vỏ trang.
// Bỏ dòng này khi AppShell đã được bọc Suspense.
export const instant = false;

export default function ArtistPage({ params }: PageProps<"/artists/[artistId]">) {
  return (
    <Suspense fallback={<DetailSkeleton />}>
      {params.then(({ artistId }) => <ArtistView key={artistId} artistId={artistId} />)}
    </Suspense>
  );
}
