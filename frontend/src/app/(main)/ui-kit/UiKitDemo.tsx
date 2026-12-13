"use client";
// Owner: [Hoàng Anh] — dữ liệu giả, chỉ để minh hoạ component. Không import file này từ trang khác.
import { useState } from "react";
import { Heart, Mail, Play, Plus, Search } from "lucide-react";
import { Artwork } from "@/components/ui/Artwork";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Card } from "@/components/ui/Card";
import { CompactCard } from "@/components/ui/CompactCard";
import { EmptyState } from "@/components/ui/EmptyState";
import { HeroBanner } from "@/components/ui/HeroBanner";
import { IconButton } from "@/components/ui/IconButton";
import { Input } from "@/components/ui/Input";
import { MediaCard } from "@/components/ui/MediaCard";
import { Modal } from "@/components/ui/Modal";
import { Pill } from "@/components/ui/Pill";
import { SectionHeader } from "@/components/ui/SectionHeader";
import { Spinner } from "@/components/ui/Spinner";
import { Tabs } from "@/components/ui/Tabs";

const PICKS = [
  { title: "Em Bé", subtitle: "Amee, Karik" },
  { title: "Đúng Cũng Thành Sai", subtitle: "Mỹ Tâm" },
  { title: "Levitating", subtitle: "Dua Lipa" },
  { title: "Yellow", subtitle: "Coldplay" },
  { title: "Blinding Lights", subtitle: "The Weeknd" },
  { title: "Ngủ Một Mình", subtitle: "HIEUTHUHAI" },
];
const MIXES = [
  { eyebrow: "Genre", title: "Pop" },
  { eyebrow: "Genre", title: "Rap/Hip Hop" },
  { eyebrow: "Genre", title: "Dance" },
  { eyebrow: "Genre", title: "Indie Pop" },
];
const TRACKS = [
  { title: "Em Bé", artist: "Amee", album: "Single", streams: 28384, sec: 30 },
  { title: "Levitating", artist: "Dua Lipa", album: "Future Nostalgia", streams: 19644, sec: 30 },
  { title: "Yellow", artist: "Coldplay", album: "Parachutes", streams: 59944, sec: 30 },
  { title: "Blinding Lights", artist: "The Weeknd", album: "After Hours", streams: 21254, sec: 30 },
];
type Period = "7d" | "month" | "all";

function Block({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section>
      <SectionHeader title={title} />
      {children}
    </section>
  );
}

export function UiKitDemo() {
  const [filter, setFilter] = useState("all");
  const [period, setPeriod] = useState<Period>("7d");
  const [modal, setModal] = useState(false);
  const [liked, setLiked] = useState<string[]>(["Yellow"]);

  return (
    <div className="mx-auto flex max-w-5xl flex-col gap-8">
      <HeroBanner
        badge="UI kit"
        title="Muzique Design System"
        description="Component dùng chung trong components/ui — quy chuẩn ở docs/conventions/design-system.md."
        actions={
          <>
            <Button><Play className="h-4 w-4 fill-current" strokeWidth={1.75} /> Phát ngay</Button>
            <Button variant="secondary"><Plus className="h-4 w-4" strokeWidth={1.75} /> Thêm vào thư viện</Button>
          </>
        }
      />

      <div className="flex gap-2 overflow-x-auto [scrollbar-width:none]">
        {["all", "Pop", "Indie", "Rap/Hip Hop", "Dance"].map((g) => (
          <Pill key={g} active={filter === g} onClick={() => setFilter(g)}>{g === "all" ? "Tất cả" : g}</Pill>
        ))}
      </div>

      <Block title="MediaCard — lưới (Quick Picks)">
        <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-6">
          {PICKS.map((p) => (
            <MediaCard key={p.title} title={p.title} subtitle={p.subtitle}
                       overlay={<IconButton aria-label={`Phát ${p.title}`} variant="accent" size="md"><Play className="h-4 w-4 fill-current" /></IconButton>} />
          ))}
        </div>
        <div className="mt-4 grid grid-cols-3 gap-4 sm:grid-cols-6">
          {["Amee", "Mỹ Tâm", "Coldplay"].map((a) => <MediaCard key={a} title={a} subtitle="Nghệ sĩ" shape="circle" />)}
        </div>
      </Block>

      <Block title="CompactCard — thẻ ngang (Daily Mixes)">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {MIXES.map((m) => <CompactCard key={m.title} eyebrow={m.eyebrow} title={m.title} />)}
        </div>
      </Block>

      <Block title="Hàng bài hát (mẫu cho SongRow — Linh)">
        <div className="rounded-xl border border-line-soft bg-surface/40 p-1.5">
          {TRACKS.map((t, i) => (
            <div key={t.title}
                 className="group grid grid-cols-[2rem_minmax(0,1fr)_auto] items-center gap-3 rounded-lg px-2 py-1.5 transition-colors duration-200 hover:bg-surface md:grid-cols-[2rem_minmax(0,2fr)_minmax(0,1.2fr)_minmax(0,1.2fr)_6rem_3.5rem_2rem]">
              <span className="text-center text-[13px] text-ink-muted tabular-nums">{String(i + 1).padStart(2, "0")}</span>
              <div className="flex min-w-0 items-center gap-3">
                <Artwork alt={t.title} seed={t.title} className="h-9 w-9 shrink-0" />
                <div className="min-w-0">
                  <p className="truncate text-sm font-medium text-ink">{t.title}</p>
                  <p className="truncate text-xs text-ink-soft md:hidden">{t.artist}</p>
                </div>
              </div>
              <span className="hidden truncate text-[13px] text-ink-soft md:block">{t.artist}</span>
              <span className="hidden truncate text-[13px] text-ink-soft md:block">{t.album}</span>
              <span className="hidden text-right text-[13px] text-ink-muted tabular-nums md:block">{t.streams.toLocaleString("vi-VN")}</span>
              <span className="hidden text-right text-[13px] text-ink-muted tabular-nums md:block">0:{String(t.sec).padStart(2, "0")}</span>
              <IconButton aria-label={liked.includes(t.title) ? "Bỏ thích" : "Thích"}
                          onClick={() => setLiked((l) => l.includes(t.title) ? l.filter((x) => x !== t.title) : [...l, t.title])}>
                <Heart className={liked.includes(t.title) ? "h-4 w-4 fill-accent text-accent" : "h-4 w-4"} strokeWidth={1.75} />
              </IconButton>
            </div>
          ))}
        </div>
      </Block>

      <div className="grid gap-8 lg:grid-cols-2">
        <Block title="Button & IconButton">
          <Card className="flex flex-col gap-4">
            <div className="flex flex-wrap gap-2">
              <Button>Primary</Button>
              <Button variant="secondary">Secondary</Button>
              <Button variant="ghost">Ghost</Button>
              <Button variant="danger">Danger</Button>
              <Button loading>Đang lưu</Button>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              <Button size="sm">Small</Button>
              <Button size="lg">Large</Button>
              <IconButton aria-label="Tìm kiếm" variant="surface"><Search className="h-4 w-4" strokeWidth={1.75} /></IconButton>
              <IconButton aria-label="Phát" variant="accent" size="md"><Play className="h-4 w-4 fill-current" /></IconButton>
              <IconButton aria-label="Thích"><Heart className="h-4 w-4" strokeWidth={1.75} /></IconButton>
            </div>
          </Card>
        </Block>

        <Block title="Input, Badge, Tabs">
          <Card className="flex flex-col gap-4">
            <Input label="Email" placeholder="ban@example.com" icon={Mail} />
            <Input label="Tên playlist" defaultValue="Chill tối" error="Tên đã tồn tại" />
            <div className="flex flex-wrap items-center gap-2">
              <Badge>New</Badge>
              <Badge>Sunday vibes</Badge>
            </div>
            <Tabs value={period} onChange={setPeriod}
                  tabs={[{ id: "7d", label: "7 ngày" }, { id: "month", label: "Tháng này" }, { id: "all", label: "Mọi lúc" }]} />
          </Card>
        </Block>
      </div>

      <div className="grid gap-8 lg:grid-cols-2">
        <Block title="EmptyState">
          <EmptyState title="Chưa có playlist" description="Tạo playlist đầu tiên để lưu bài hát yêu thích."
                      action={<Button size="sm"><Plus className="h-4 w-4" strokeWidth={1.75} /> Tạo playlist</Button>} />
        </Block>
        <Block title="Spinner, Modal">
          <Card className="flex flex-col items-start gap-4">
            <Spinner />
            <Button variant="secondary" onClick={() => setModal(true)}>Mở modal</Button>
          </Card>
        </Block>
      </div>

      <Modal open={modal} onClose={() => setModal(false)} title="Xoá playlist?"
             footer={<><Button variant="ghost" onClick={() => setModal(false)}>Huỷ</Button><Button variant="danger" onClick={() => setModal(false)}>Xoá</Button></>}>
        Playlist “Chill tối” sẽ bị xoá vĩnh viễn. Bài hát trong đó không bị ảnh hưởng.
      </Modal>
    </div>
  );
}
