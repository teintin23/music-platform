// Owner: [Linh] — docs/api/search.md
import { http } from "@/services/http";
import type { SearchResponse } from "@/types/catalog";

export const searchService = {
  /** q: 1-100 ký tự; limit áp cho từng nhóm (tối đa 50). */
  search: (q: string, limit = 10) => http<SearchResponse>(`/search?q=${encodeURIComponent(q)}&limit=${limit}`),
};
