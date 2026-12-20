// Owner: [Linh] — thông báo lỗi tiếng Việt theo ErrorResponse.code.
import { HttpError } from "@/services/http";

const MESSAGES: Record<string, string> = {
  UNAUTHORIZED: "Phiên đăng nhập đã hết hạn. Hãy đăng nhập lại.",
  FORBIDDEN: "Bạn không có quyền thực hiện thao tác này.",
  NOT_FOUND: "Nội dung không tồn tại hoặc đã bị gỡ.",
  ALREADY_ARTIST: "Tài khoản này đã có hồ sơ nghệ sĩ.",
  ADMIN_CANNOT_BE_ARTIST: "Tài khoản quản trị không thể trở thành nghệ sĩ.",
  NOT_AN_ARTIST: "Bạn cần tạo hồ sơ nghệ sĩ trước.",
  INVALID_AUDIO: "File nhạc phải là MP3 và không quá 10 MB.",
  DURATION_OUT_OF_RANGE: "Bài hát phải dài từ 15 đến 30 giây.",
  GENRE_REQUIRED: "Hãy chọn ít nhất một thể loại.",
  STORAGE_ERROR: "Không lưu được file. Hãy thử lại sau.",
  INTERNAL_ERROR: "Máy chủ gặp lỗi. Hãy thử lại sau.",
};

export function errorMessage(error: unknown): string {
  if (error instanceof HttpError) {
    return (error.body && MESSAGES[error.body.code]) ?? error.message;
  }
  // fetch() ném TypeError khi không kết nối được
  if (error instanceof TypeError) return "Không kết nối được máy chủ.";
  return error instanceof Error ? error.message : "Đã có lỗi xảy ra.";
}

export const isNotFound = (error: unknown) => error instanceof HttpError && error.status === 404;
