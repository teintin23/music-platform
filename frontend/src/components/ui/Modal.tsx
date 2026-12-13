"use client";
// [SHARED] UI kit — dùng <dialog> gốc của trình duyệt (Esc để đóng, focus trap sẵn).
import { useEffect, useRef } from "react";
import { X } from "lucide-react";
import { IconButton } from "@/components/ui/IconButton";

export interface ModalProps {
  open: boolean;
  onClose: () => void;
  title: string;
  children: React.ReactNode;
  footer?: React.ReactNode;
}

export function Modal({ open, onClose, title, children, footer }: ModalProps) {
  const ref = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = ref.current;
    if (!dialog) return;
    if (open && !dialog.open) dialog.showModal();
    if (!open && dialog.open) dialog.close();
  }, [open]);

  return (
    <dialog
      ref={ref}
      onClose={onClose}
      onClick={(e) => e.target === ref.current && onClose()}
      className="m-auto w-[min(92vw,28rem)] rounded-2xl border border-line bg-shell p-0 text-ink shadow-2xl backdrop:bg-black/60 backdrop:backdrop-blur-sm"
    >
      <div className="flex items-center justify-between px-5 pt-4 pb-2">
        <h2 className="text-base font-semibold tracking-[-0.01em]">{title}</h2>
        <IconButton aria-label="Đóng" onClick={onClose}>
          <X className="h-4 w-4" strokeWidth={1.75} />
        </IconButton>
      </div>
      <div className="px-5 py-3 text-sm text-ink-soft">{children}</div>
      {footer && <div className="flex justify-end gap-2 px-5 pt-2 pb-5">{footer}</div>}
    </dialog>
  );
}
