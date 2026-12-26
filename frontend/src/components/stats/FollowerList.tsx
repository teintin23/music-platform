"use client";

// Import Page từ @/types/common, FollowerItem từ @/types/stats
import type { Page } from "@/types/common";
import type { FollowerItem } from "@/types/stats";

export function FollowerList({ followers }: { followers: Page<FollowerItem> | null }) {
  if (!followers || followers.items.length === 0) {
    return (
      <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
        <h3 className="text-sm font-medium text-zinc-300 mb-3">Người theo dõi gần đây</h3>
        <p className="text-sm text-zinc-500">Chưa có người theo dõi</p>
      </div>
    );
  }

  return (
    <div className="rounded-lg border border-zinc-800 bg-zinc-900/50 p-4">
      <h3 className="text-sm font-medium text-zinc-300 mb-3">
        Người theo dõi gần đây ({followers.totalItems})
      </h3>
      <ul className="space-y-2">
        {followers.items.map((item: FollowerItem) => (
          <li key={item.user.id} className="flex items-center justify-between text-sm">
            <span className="text-white">{item.user.username}</span>
            <span className="text-zinc-500 text-xs">
              {new Date(item.followedTime).toLocaleDateString("vi-VN")}
            </span>
          </li>
        ))}
      </ul>
    </div>
  );
}