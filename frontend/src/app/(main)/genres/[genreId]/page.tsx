// Owner: [Linh]
import { Suspense } from "react";
import { SongListSkeleton } from "@/components/catalog/Skeletons";
import { GenreView } from "@/components/catalog/GenreView";

export const metadata = { title: "Thể loại" };

// AppShell ở (main)/layout.tsx gọi usePathname() ngoài <Suspense>, route động không prerender được vỏ trang.
// Bỏ dòng này khi AppShell đã được bọc Suspense.
export const instant = false;

export default function GenrePage({ params }: PageProps<"/genres/[genreId]">) {
  return (
    <Suspense fallback={<SongListSkeleton />}>
      {params.then(({ genreId }) => <GenreView key={genreId} genreId={genreId} />)}
    </Suspense>
  );
}
