# Design system — Muzique

> **[SHARED]** Bắt buộc với **mọi** AI agent (Claude Code, Codex, Cursor, Copilot, Gemini…) và người khi tạo/sửa giao diện.
> Đọc file này **trước** khi viết bất kỳ component hay trang nào trong `frontend/`. Sửa file = PR `shared:`.
> Phong cách: **Modern Dark Glassmorphism & Elevated Surface**. Ảnh tham chiếu: [`docs/design/muzique-reference.png`](../design/muzique-reference.png).

## 0. Áp dụng trong repo (đọc trước)

1. **Tên sản phẩm: Muzique.** Dùng hằng `APP_NAME` và logo `<Brand />` từ `components/layout/Brand.tsx`; không tự viết lại tên/logo.
2. **Không chép mã hex vào component.** Bảng màu §2 đã khai báo thành token Tailwind trong `frontend/src/app/globals.css`:

   | Token (class Tailwind) | Giá trị | Dùng cho |
   |---|---|---|
   | `bg-canvas` | `#0D0E12` | nền vùng nội dung |
   | `bg-shell` | `#13141A` | sidebar, header, modal, dropdown |
   | `bg-surface` | `#191B23` | card, ô tìm kiếm, pill thường |
   | `bg-surface-hover` | `#242731` | hover, item đang active |
   | `bg-glass` + `backdrop-blur-lg` | `rgba(19,20,26,.85)` | player bar, thanh sticky |
   | `bg-accent` / `hover:bg-accent-hover` | `#6366F1` / `#4F46E5` | nút chính, progress, icon active |
   | `bg-badge` | gradient tím 20% | badge/tag |
   | `text-ink` / `text-ink-soft` / `text-ink-muted` | `#F8FAFC` / `#94A3B8` / `#64748B` | chữ chính / phụ / nhãn, số thứ tự |
   | `border-line` / `border-line-soft` | trắng 6% / 4% | viền card, khung, phân cách |
   | `text-danger`, `bg-online` | đỏ nhạt, xanh lá | lỗi, chấm online |

   Thiếu token → đề xuất thêm trong PR `shared:` (sửa `globals.css` + bảng này), không dùng `zinc-*`, `emerald-*`, `#fff`.
3. **Dùng component có sẵn trước khi tự viết.** `frontend/src/components/ui/` [SHARED, bản đầu: Hoàng Anh]:
   `Button` (primary · secondary kính mờ · ghost · danger; sm/md/lg; `loading`), `IconButton` (tròn; ghost · surface · accent cho Play), `Input` (label, error, hint, `icon`), `Card` (`interactive`), `Artwork` (ảnh bìa + gradient dự phòng), `MediaCard` (lưới Quick Picks; `shape="circle"` cho nghệ sĩ; `overlay` cho nút Play), `CompactCard` (thẻ ngang 72px), `Pill` + `Tabs` (filter pill), `Badge`, `Avatar` (`online`), `SectionHeader`, `HeroBanner`, `Modal`, `Spinner`, `EmptyState`.
   **Xem trực tiếp tất cả ở trang `/ui-kit`** (chạy `npm run dev`). Cần biến thể mới → đề xuất trong PR `shared:`, không copy rồi sửa lệch.
4. **Khung app đã có sẵn** (`components/layout/`: `AppShell`, `Sidebar`, `Header`, `MobileDrawer`, `navItems.ts`). Trang mới chỉ render phần nội dung bên trong `<main>`; thêm link sidebar = thêm 1 dòng vào `navItems.ts` (dòng của mình).
5. **Icon:** chỉ `lucide-react`, `strokeWidth={1.75}`, cỡ `h-4 w-4` (trong nút) hoặc `h-[18px] w-[18px]` (menu). Không dùng emoji/ký tự làm icon.
6. **Ngôn ngữ giao diện:** tiếng Việt (nhãn, thông báo lỗi, empty state). Tên riêng (bài, nghệ sĩ, genre) giữ nguyên.

---

## 1. Triết Lý Thiết Kế (Design Philosophy)
* **Thẩm mỹ tổng thể:** Tối giản, hiện đại, sang trọng theo phong cách Dark Mode chuyên sâu (tương tự Spotify, Apple Music, Linear).
* **Phân cấp chiều sâu (Elevation & Depth):** Thay vì dùng drop-shadow nặng nề, sử dụng sự chênh lệch sắc độ của các gam màu tối (từ đen sâu đến xám than) kết hợp với viền siêu mảnh (`1px solid`) và hiệu ứng làm mờ hậu cảnh (`backdrop-blur`) để tạo các lớp giao diện nổi.
* **Điểm nhấn có tiết chế:** Nền tối chiếm 85% không gian để làm nổi bật nội dung media (hình ảnh, artwork) và các nút hành động chính mang sắc tím Indigo/Violet.

---

## 2. Hệ Thống Màu Sắc (Color Palette)

Sử dụng các mã màu (hoặc biến CSS / Tailwind classes tương đương) sau đây xuyên suốt ứng dụng:

### Nền & Bề mặt (Backgrounds & Surfaces)
* **Main Canvas (Nền chính khu vực nội dung):** `#0D0E12` (Đen sâu hơi ngả xanh lạnh)
* **Sidebar & Topbar Background:** `#13141A` (Tối hơn một chút so với card, tạo khung bao bọc)
* **Card / Elevated Surface (Thẻ nội dung, ô tìm kiếm):** `#191B23`
* **Card Hover / Active Item Background:** `#242731`
* **Glassmorphic Player / Sticky Bar:** `rgba(19, 20, 26, 0.85)` kết hợp `backdrop-filter: blur(16px)`

### Màu Nhấn & Thương Hiệu (Accents & Brand)
* **Primary Accent (Nút chính, thanh tiến trình, icon active):** `#6366F1` (Indigo-500) hoặc `#7C3AED` (Violet-600)
* **Primary Hover:** `#4F46E5`
* **Badge / Tag Gradient:** `linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(168, 85, 247, 0.2))`

### Chữ & Biểu Tượng (Typography & Icons)
* **Text Primary (Tiêu đề chính, tên bài hát active):** `#F8FAFC` (Trắng ngà dịu mắt, không dùng trắng tinh `#FFFFFF` cho văn bản dài)
* **Text Secondary (Tên nghệ sĩ, mô tả phụ):** `#94A3B8` (Slate-400)
* **Text Muted (Nhãn danh mục, thời gian, số thứ tự):** `#64748B` (Slate-500)

### Đường Viền & Phân Cách (Borders & Dividers)
* **Subtle Border:** `rgba(255, 255, 255, 0.06)` hoặc `#22252E` (Dùng cho viền card, khung sidebar, thanh player).

---

## 3. Typography & Phân Cấp Chữ

* **Font Family:** `Inter`, `Plus Jakarta Sans`, hoặc `Geist Sans` (Sans-serif hiện đại, hỗ trợ tốt tiếng Việt và số dạng tabular).
* **Quy tắc kích thước & độ đậm:**
  * **Hero Title:** `28px - 32px`, `font-weight: 700`, `letter-spacing: -0.02em`
  * **Section Heading (VD: Quick Picks, Trending):** `18px - 20px`, `font-weight: 600`, `letter-spacing: -0.01em`
  * **Card Title / Row Primary Text:** `14px - 15px`, `font-weight: 500`
  * **Subtitle / Metadata:** `12px - 13px`, `font-weight: 400`, màu `Text Secondary`
  * **Sidebar Group Label (VD: DISCOVER, MY LIBRARY):** `11px`, `font-weight: 600`, `text-transform: uppercase`, `letter-spacing: 0.08em`, màu `Text Muted`
  * **Con số (Thời lượng, lượt nghe, số thứ tự):** Bắt buộc dùng `font-variant-numeric: tabular-nums` để các cột thẳng hàng tuyệt đối.

---

## 4. Cấu Trúc Bố Cục Chuẩn (Layout Architecture)

Ứng dụng sử dụng bố cục **App Shell** cố định khung ngoài, chỉ cuộn khu vực nội dung chính:

1. **Left Sidebar (`width: 240px` - Cố định bên trái):**
   * **Top:** Logo thương hiệu (Icon sóng âm màu tím + Tên app chữ trắng).
   * **Middle (Scrollable):** Các nhóm menu được phân tách rõ ràng bởi khoảng trống (`gap: 24px`). Item đang active có nền `#242731`, bo góc `8px`, chữ trắng và icon sáng màu.
   * **Bottom (Pinned):** Khu vực thông tin User Profile (Avatar tròn + Tên) và một thẻ CTA nổi bật nhẹ (VD: nút nâng cấp tài khoản có viền tím mờ).
2. **Top Header (`height: 64px` - Sticky trên cùng của vùng Main):**
   * **Left:** Nút điều hướng Back/Forward tròn nhỏ (`32px`) + Thanh tìm kiếm dạng pill/rounded (`border-radius: 10px`, nền `#191B23`, có icon kính lúp và placeholder mờ).
   * **Center/Right:** Dãy **Filter Pills** (VD: All, Music, Podcasts...). Pill đang chọn có nền `#F8FAFC` và chữ đen `#0D0E12` (tạo độ tương phản cao nhất); các pill chưa chọn có nền `#191B23` và chữ `#94A3B8`.
   * **Far Right:** Các icon tiện ích (Thông báo, Cài đặt) và Avatar người dùng có chấm xanh trạng thái online.
3. **Main Content Area (Scrollable, `padding: 24px 32px`):**
   * Các section xếp dọc với khoảng cách đều nhau (`gap: 32px`).
   * **Hero Banner:** Bo góc lớn (`16px`), nền gradient mờ lấy cảm hứng từ màu sắc của ảnh bìa bên phải (Mesh/Blurred background effect). Gồm Badge nhỏ phía trên, Tiêu đề lớn, Mô tả ngắn, và cụm nút CTA (Nút chính màu tím `#6366F1` + Nút phụ nền kính mờ `rgba(255,255,255,0.1)`).
4. **Bottom Persistent Bar (`height: 80px` - Cố định dưới cùng toàn màn hình):**
   * Chia làm 3 cột cân đối (`grid-template-columns: 1fr 2fr 1fr`):
     * *Trái:* Thumbnail vuông bo góc (`48x48px`), tên đối tượng, mô tả phụ, nút Like/Action nhỏ.
     * *Giữa:* Cụm nút điều khiển trung tâm (Nút Play/Pause hình tròn màu tím nổi bật ở giữa) + Thanh tiến trình (Progress bar) mảnh (`4px`) với nút kéo tròn trắng và thời gian hai đầu.
     * *Phải:* Thanh điều chỉnh âm lượng và các icon mở rộng (Queue, Device, Fullscreen).

---

## 5. Quy Chuẩn Component (Component Patterns)

* **Bo góc (Border Radius):**
  * Khung ứng dụng / Hero Banner: `16px` (`rounded-2xl`)
  * Card / Container: `12px` (`rounded-xl`)
  * Ảnh thumbnail bên trong Card: `8px` (`rounded-lg`)
  * Nút bấm (Buttons) & Input: `8px` đến `9999px` (Pill cho filter/tags, `8px` cho nút hành động chính).
* **Grid Cards (VD: Quick Picks):**
  * Card có nền `#191B23`, padding `12px`, viền mỏng `1px solid rgba(255,255,255,0.04)`.
  * Ảnh tỷ lệ `1:1` chiếm trọn chiều rộng bên trong card, bên dưới là tiêu đề (1 dòng, truncate nếu dài) và phụ đề.
  * Hiệu ứng Hover: Nền chuyển sang `#242731`, chuyển động mượt `transition: all 0.2s ease`.
* **Horizontal Compact Cards (VD: Daily Mixes):**
  * Bố cục ngang: Ảnh vuông nhỏ bên trái (`56x56px`), chữ bên phải, chiều cao thẻ gọn gàng (`72px`), giúp tiết kiệm không gian dọc.
* **Data List / Table Rows (VD: Trending Songs):**
  * Không dùng đường kẻ ngang chia từng hàng (no horizontal dividers). Phân tách các hàng bằng khoảng cách và hiệu ứng hover nền `#191B23` bo góc `8px`.
  * Căn chỉnh cột rõ ràng: `[Số thứ tự] - [Ảnh + Tên] - [Thông tin phụ 1] - [Thông tin phụ 2] - [Chỉ số] - [Thời lượng] - [Icon Action]`.

---

## 6. Quy Tắc Viết Code (cho mọi AI agent và người)

1. **Tech Stack ưu tiên:** Sử dụng **Tailwind CSS** (với các class tùy chỉnh hoặc arbitrary values nếu cần khớp chính xác mã màu) và **Lucide Icons** (nét mảnh `stroke-width: 1.75`) để đảm bảo độ sắc nét đồng bộ.
2. **Trạng thái tương tác (Micro-interactions):** Mọi phần tử có thể click (card, hàng danh sách, nút bấm, pill) đều phải có trạng thái `hover:`, `active:` và `transition-colors duration-200`.
3. **Responsive & Overflow:** Đảm bảo văn bản dài luôn có `truncate` (dấu `...`), không bao giờ làm vỡ khung layout. Trên màn hình nhỏ, Sidebar có thể thu gọn thành drawer hoặc bottom nav.
4. **Tính nhất quán:** Khi được yêu cầu tạo một trang mới (ví dụ: trang Chi tiết, trang Cài đặt, trang Hồ sơ, hay Dashboard quản lý), **tuyệt đối không** đổi sang nền sáng hay dùng màu sắc lạc tông. Hãy tái sử dụng đúng cấu trúc Card, Pill, Sidebar và Bảng màu đã định nghĩa ở trên.

---

## 7. Áp mockup vào tính năng thật của Muzique

Mockup có vài thứ dự án **không làm** (Podcast, Radio, Live, Premium, thông báo). Quy đổi như sau — không tự thêm tính năng ngoài đặc tả:

| Trong mockup | Ở Muzique | Owner |
|---|---|---|
| Sidebar Discover / My Library / Playlists | **Khám phá** (Trang chủ, Tìm kiếm, Bảng xếp hạng) · **Thư viện** (Playlist, Bài đã thích, Đang theo dõi, Thống kê) · **Không gian làm việc** (Studio hoặc Quản trị) | Hoàng Anh (`navItems.ts`) |
| Thẻ "Go Premium" ở đáy sidebar | Thẻ CTA theo vai trò: khách → Đăng nhập · listener → Trở thành artist · artist → Mở Studio · admin → Bảng điều khiển | Hoàng Anh |
| Filter pills ở header (All, Music, Podcasts…) | **Không** đặt cố định ở header. Dùng `<Tabs>`/`<Pill>` trong trang: search (Tất cả · Bài hát · Nghệ sĩ · Album), charts (7 ngày · Tháng này · Mọi lúc; Bài hát · Nghệ sĩ · Listener), home (lọc theo genre) | trang tương ứng |
| Icon chuông thông báo | Không có. Header chỉ có Cài đặt (→ `/account`) + avatar | Hoàng Anh |
| Hero "After Hours & Lofi Chill" | `HeroBanner` ở home: bài/album mới nhất hoặc genre nổi bật | Linh |
| Quick Picks | `MediaCard` — bài/album mới (Newest releases), nghệ sĩ (`shape="circle"`) | Linh |
| Your Daily Mixes | `CompactCard` — genre (`/genres/[id]`), playlist của tôi | Linh / Hoàng Anh |
| Trending Songs (bảng) | `components/catalog/SongRow` theo mẫu hàng ở `/ui-kit`: `[#] [ảnh+tên] [nghệ sĩ] [album] [lượt nghe] [thời lượng] [♥]`, số dùng `tabular-nums`, không kẻ ngang | Linh (SongRow), Tuấn Anh (charts) |
| Player bar đáy | `components/player/PlayerBar`, truyền vào `AppShell` qua prop `player` (xem `app/(main)/layout.tsx`); `h-20 bg-glass backdrop-blur-lg border-t border-line`, lưới `1fr 2fr 1fr` | Tuấn Anh |
| Trang admin / studio / stats / dashboard | Cùng nền tối, cùng `Card`/`Pill`/bảng; biểu đồ dùng `accent` làm màu chính | owner trang |
