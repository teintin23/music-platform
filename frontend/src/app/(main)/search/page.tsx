// Owner: [Linh]
import { Suspense } from "react";
import { SearchView } from "@/components/search/SearchView";

export const metadata = { title: "Tìm kiếm" };

export default function SearchPage() {
  return (
    <Suspense>
      <SearchView />
    </Suspense>
  );
}
