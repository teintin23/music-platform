// Owner: Tuan Anh · Contract: docs/api/playback.md
// TODO(S1-HA-02/03): Replace inline http() with `import { http } from "@/services/http"`
// once Hoàng Anh merges the shared http client.

import type { RecordPlayRequest, RecordPlayResponse } from "@/types/playback";

async function http<T>(path: string, init?: RequestInit): Promise<T> {
  const token = typeof window !== "undefined" ? localStorage.getItem("mp_token") : null;
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...((init?.headers as Record<string, string>) || {}),
  };
  if (token) headers["Authorization"] = `Bearer ${token}`;

  const res = await fetch(`/api${path}`, { ...init, headers });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: res.statusText }));
    throw new Error(err.message || `HTTP ${res.status}`);
  }
  if (res.status === 204) return undefined as T;
  return res.json() as Promise<T>;
}

export const playbackService = {
  recordPlay: (req: RecordPlayRequest) =>
    http<RecordPlayResponse>("/plays", {
      method: "POST",
      body: JSON.stringify(req),
    }),
};