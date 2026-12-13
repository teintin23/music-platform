// [SHARED] UI kit.
import { cn } from "@/lib/cn";

export function Card({ className, ...rest }: React.HTMLAttributes<HTMLDivElement>) {
  return <div {...rest} className={cn("rounded-xl border border-zinc-800 bg-zinc-900/60 p-4", className)} />;
}
