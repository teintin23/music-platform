// Owner: [Linh]
import { Suspense } from "react";
import { DetailSkeleton } from "@/components/catalog/Skeletons";
import { AlbumView } from "@/components/catalog/AlbumView";

export const metadata = { title: "Album" };

// AppShell ở (main)/layout.tsx gọi usePathname() ngoài <Suspense>, route động không prerender được vỏ trang.
// Bỏ dòng này khi AppShell đã được bọc Suspense.
export const instant = false;

export default function AlbumPage({ params }: PageProps<"/albums/[albumId]">) {
  return (
    <Suspense fallback={<DetailSkeleton />}>
      {params.then(({ albumId }) => <AlbumView key={albumId} albumId={albumId} />)}
    </Suspense>
  );
}
