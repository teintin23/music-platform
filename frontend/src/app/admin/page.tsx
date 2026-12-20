// Owner: [Hoàng Anh] — trang vào khu quản trị.
import Link from "next/link";
import { ChartPie, Disc3, Tags } from "lucide-react";
import { Card } from "@/components/ui/Card";

const SECTIONS = [
  { href: "/admin/dashboard", title: "Bảng điều khiển", desc: "Số liệu nền tảng, stream theo ngày, bảng xếp hạng, follower.", icon: ChartPie },
  { href: "/admin/catalog", title: "Kiểm duyệt catalogue", desc: "Tìm, sửa, gỡ và khôi phục bài hát, album, nghệ sĩ.", icon: Disc3 },
  { href: "/admin/genres", title: "Genre", desc: "Thêm, đổi tên, xoá genre không còn bài dùng.", icon: Tags },
];

export default function AdminHomePage() {
  return (
    <div className="flex flex-col gap-6">
      <h1 className="text-[28px] font-bold tracking-[-0.02em] text-ink">Quản trị</h1>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {SECTIONS.map(({ href, title, desc, icon: Icon }) => (
          <Link key={href} href={href} className="rounded-xl focus-visible:outline-2 focus-visible:outline-accent">
            <Card interactive className="flex h-full flex-col gap-3 p-5">
              <span className="flex h-10 w-10 items-center justify-center rounded-full bg-surface-hover text-accent">
                <Icon aria-hidden className="h-[18px] w-[18px]" strokeWidth={1.75} />
              </span>
              <div>
                <p className="text-[15px] font-medium text-ink">{title}</p>
                <p className="mt-1 text-[13px] text-ink-soft">{desc}</p>
              </div>
            </Card>
          </Link>
        ))}
      </div>
    </div>
  );
}
