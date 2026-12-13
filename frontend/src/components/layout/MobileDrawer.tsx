"use client";
// [SHARED] Sidebar dạng drawer cho màn hình < md (design-system §6.3). Đóng khi bấm nền, Esc, hoặc đổi trang (AppShell lo).
import { useEffect } from "react";
import { X } from "lucide-react";
import { IconButton } from "@/components/ui/IconButton";
import { SidebarContent } from "@/components/layout/Sidebar";
import { cn } from "@/lib/cn";

export function MobileDrawer({ open, onClose }: { open: boolean; onClose: () => void }) {
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => e.key === "Escape" && onClose();
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [open, onClose]);

  return (
    <div className={cn("fixed inset-0 z-40 md:hidden", open ? "pointer-events-auto" : "pointer-events-none")} aria-hidden={!open}>
      <div onClick={onClose}
           className={cn("absolute inset-0 bg-black/60 backdrop-blur-sm transition-opacity duration-200", open ? "opacity-100" : "opacity-0")} />
      <aside
        role="dialog"
        aria-modal="true"
        aria-label="Menu"
        className={cn(
          "absolute inset-y-0 left-0 w-[260px] border-r border-line bg-shell shadow-2xl transition-transform duration-200",
          open ? "translate-x-0" : "-translate-x-full",
        )}
      >
        <IconButton aria-label="Đóng menu" onClick={onClose} className="absolute top-4 right-3 z-10">
          <X className="h-4 w-4" strokeWidth={1.75} />
        </IconButton>
        <SidebarContent />
      </aside>
    </div>
  );
}
