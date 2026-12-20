// Owner: [Hoàng Anh] — thông báo lỗi tiếng Việt cho thư viện (docs/api/library.md).
import { HttpError } from "@/services/http";

const MESSAGES: Record<string, string> = {
  SONG_ALREADY_IN_PLAYLIST: "Bài này đã có trong playlist.",
  INVALID_PLAYLIST_ORDER: "Danh sách đã thay đổi ở nơi khác. Hãy tải lại trang.",
  NOT_FOUND: "Nội dung không tồn tại hoặc đã bị gỡ.",
  FORBIDDEN: "Bạn không có quyền sửa playlist này.",
  UNAUTHORIZED: "Phiên đăng nhập đã hết hạn. Hãy đăng nhập lại.",
  VALIDATION_FAILED: "Tên playlist cần 1–100 ký tự.",
};

export function libraryError(err: unknown, fallback = "Đã có lỗi xảy ra."): string {
  if (err instanceof HttpError) return (err.body && MESSAGES[err.body.code]) ?? err.message;
  if (err instanceof TypeError) return "Không kết nối được máy chủ.";
  return err instanceof Error ? err.message : fallback;
}
