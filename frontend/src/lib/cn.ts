// [SHARED] Ghép className, bỏ giá trị falsy. (Không cần thêm thư viện clsx.)
export function cn(...classes: Array<string | false | null | undefined>): string {
  return classes.filter(Boolean).join(" ");
}
