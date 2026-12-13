// [SHARED] Kiểu dữ liệu dùng chung, khớp với backend common/dto. Chỉ sửa qua PR có review.

/** Body lỗi chuẩn trả về từ GlobalExceptionHandler. */
export interface ApiError {
  status: number;
  code: string;
  message: string;
  timestamp: string;
}

/** Trang dữ liệu chuẩn, khớp PageResponse<T> phía backend. */
export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

export type Id = number;
