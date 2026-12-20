// Owner: [Hoàng Anh] — US-12 quản lý genre, Rule 11 (S2-HA-04)
import { GenreManager } from "@/components/admin/GenreManager";

export const metadata = { title: "Genre" };

export default function AdminGenresPage() {
  return (
    <div className="flex flex-col gap-4">
      <h1 className="text-[28px] font-bold tracking-[-0.02em] text-ink">Genre</h1>
      <GenreManager />
    </div>
  );
}
