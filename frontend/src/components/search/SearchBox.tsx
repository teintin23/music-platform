"use client";
// Owner: [Linh] — US-11-AC5: cập nhật ?q= sau 300 ms ngừng gõ.
import { useEffect, useState } from "react";
import { usePathname, useRouter } from "next/navigation";
import { Search } from "lucide-react";
import { Input } from "@/components/ui/Input";

const DEBOUNCE_MS = 300;

/** q: từ khoá đang có trên URL. */
export function SearchBox({ q }: { q: string }) {
  const router = useRouter();
  const pathname = usePathname();
  const [text, setText] = useState(q);
  /** Từ khoá do chính ô này đưa lên URL gần nhất */
  const [pushed, setPushed] = useState(q);
  const [seenQ, setSeenQ] = useState(q);

  // URL đổi từ nơi khác (ô tìm trên header, nút back) thì chép vào ô; URL đổi do mình gõ thì giữ nguyên chữ đang gõ.
  if (q !== seenQ) {
    setSeenQ(q);
    if (q !== pushed) {
      setText(q);
      setPushed(q);
    }
  }

  useEffect(() => {
    const keyword = text.trim();
    if (keyword === pushed) return;
    const timer = setTimeout(() => {
      setPushed(keyword);
      router.replace(keyword ? `${pathname}?q=${encodeURIComponent(keyword)}` : pathname, { scroll: false });
    }, DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [text, pushed, pathname, router]);

  return (
    <Input type="search" icon={Search} value={text} maxLength={100} autoFocus aria-label="Từ khoá tìm kiếm"
           placeholder="Bạn muốn nghe gì?" onChange={(e) => setText(e.target.value)} />
  );
}
