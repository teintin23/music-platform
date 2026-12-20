// Owner: [Hoàng Anh] — US-12 Kiểm duyệt catalogue (S2-HA-04)
import { CatalogTable } from "@/components/admin/CatalogTable";

export const metadata = { title: "Kiểm duyệt" };

export default function AdminCatalogPage() {
  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-[28px] font-bold tracking-[-0.02em] text-ink">Kiểm duyệt catalogue</h1>
      <CatalogTable />
    </div>
  );
}
