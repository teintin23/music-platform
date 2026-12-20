// Owner: [Linh] — giới hạn khớp backend (docs/api/catalog.md), kiểm trước khi gửi để báo lỗi sớm.
const MB = 1024 * 1024;

export const TITLE_MAX = 150;
export const ARTIST_NAME_MAX = 100;
export const AVATAR_MAX_BYTES = 2 * MB;
export const COVER_MAX_BYTES = 10 * MB;
export const IMAGE_ACCEPT = "image/jpeg,image/png,image/webp,image/gif";

const AUDIO_MAX_BYTES = 10 * MB;
const MIN_SEC = 15;
const MAX_SEC = 30;

/** Trả thông báo lỗi, hoặc null nếu hợp lệ. */
export function checkImage(file: File, maxBytes: number): string | null {
  if (!IMAGE_ACCEPT.split(",").includes(file.type)) return "Ảnh phải là JPEG, PNG, WebP hoặc GIF.";
  if (file.size > maxBytes) return `Ảnh không được quá ${maxBytes / MB} MB.`;
  return null;
}

export function checkAudio(file: File): string | null {
  if (file.type !== "audio/mpeg") return "File nhạc phải là MP3.";
  if (file.size > AUDIO_MAX_BYTES) return "File nhạc không được quá 10 MB.";
  return null;
}

export function checkDuration(seconds: number): string | null {
  return seconds < MIN_SEC || seconds > MAX_SEC ? `Bài hát phải dài từ 15 đến 30 giây (file này dài ${seconds} giây).` : null;
}

/** Thời lượng làm tròn đến giây. */
export function measureDuration(file: File): Promise<number> {
  const url = URL.createObjectURL(file);
  return new Promise<number>((resolve, reject) => {
    const audio = new Audio();
    audio.preload = "metadata";
    audio.onloadedmetadata = () =>
      Number.isFinite(audio.duration) ? resolve(Math.round(audio.duration)) : reject(new Error("Không đọc được thời lượng file nhạc."));
    audio.onerror = () => reject(new Error("Không đọc được file nhạc. File có thể bị hỏng."));
    audio.src = url;
  }).finally(() => URL.revokeObjectURL(url));
}
