// Owner: [Hoàng Anh]
import { Suspense } from "react";
import { DetailSkeleton } from "@/components/catalog/Skeletons";
import { PlaylistView } from "@/components/library/PlaylistView";

export const metadata = { title: "Playlist" };

// Giống các trang động của catalog: AppShell gọi usePathname() ngoài <Suspense>.
export const instant = false;

export default function PlaylistPage({ params }: PageProps<"/playlists/[playlistId]">) {
  return (
    <Suspense fallback={<DetailSkeleton />}>
      {params.then(({ playlistId }) => <PlaylistView key={playlistId} playlistId={playlistId} />)}
    </Suspense>
  );
}
