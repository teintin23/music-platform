// Owner: Tuan Anh · Charts page (spec 4.6)
import { ChartTabs } from "@/components/charts/ChartTabs";

export default function ChartsPage() {
  return (
    <section className="space-y-4">
      <div>
        <h1 className="text-2xl font-semibold">Charts</h1>
        <p className="mt-1 text-sm text-zinc-400">
          Bảng xếp hạng bài hát, nghệ sĩ và người nghe.
        </p>
      </div>
    
      <ChartTabs />
    </section>
  );
}
