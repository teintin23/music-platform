// [SHARED] App shell cho listener: sidebar + nội dung + player bar cố định ở đáy.
// Chỉ sửa qua PR có review. Mỗi người chỉ thêm link sidebar của mình trong components/layout/Sidebar.
export default function MainLayout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex min-h-screen flex-col">
      <div className="flex flex-1">
        {/* TODO(SHARED): <Sidebar /> — components/layout/Sidebar.tsx */}
        <main className="flex-1 p-6">{children}</main>
      </div>
      {/* TODO(Tuấn Anh): <PlayerBar /> — components/player/PlayerBar.tsx */}
    </div>
  );
}
