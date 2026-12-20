"use client";
// Owner: [Hoàng Anh] — contract: docs/api/README.md §4 (useAuth).
// Store toàn cục (useSyncExternalStore): gọi useAuth() ở bất kỳ component nào, KHÔNG cần bọc Provider.

import { useEffect, useSyncExternalStore } from "react";
import { HttpError, getToken, setToken } from "@/services/http";
import { authService } from "@/services/auth.service";
import { userService } from "@/services/user.service";
import type { AuthResponse, LoginRequest, RegisterRequest } from "@/types/auth";
import type { MeResponse } from "@/types/user";

export const AUTH_COOKIE = "mp_token";

interface AuthState {
  user: MeResponse | null;
  loading: boolean;
}

const SERVER_SNAPSHOT: AuthState = { user: null, loading: true };
let state: AuthState = SERVER_SNAPSHOT;
let initialized = false;
const listeners = new Set<() => void>();

function setState(next: AuthState) {
  state = next;
  listeners.forEach((l) => l());
}

function subscribe(listener: () => void) {
  listeners.add(listener);
  return () => listeners.delete(listener);
}

/** Cookie để src/proxy.ts (chạy phía server) biết đã đăng nhập. Token vẫn gửi qua header Authorization. */
function writeCookie(token: string | null, expiresAt?: string) {
  if (typeof document === "undefined") return;
  if (!token) {
    document.cookie = `${AUTH_COOKIE}=; Path=/; Max-Age=0; SameSite=Lax`;
    return;
  }
  const maxAge = expiresAt
    ? Math.max(0, Math.floor((new Date(expiresAt).getTime() - Date.now()) / 1000))
    : 60 * 60 * 24;
  document.cookie = `${AUTH_COOKIE}=${token}; Path=/; Max-Age=${maxAge}; SameSite=Lax`;
}

function saveSession(res: AuthResponse) {
  setToken(res.token);
  writeCookie(res.token, res.expiresAt);
  setState({ user: res.user, loading: false });
}

function clearSession() {
  setToken(null);
  writeCookie(null);
  setState({ user: null, loading: false });
}

async function refresh(): Promise<void> {
  if (!getToken()) {
    clearSession();
    return;
  }
  try {
    const me = await userService.me();
    setState({ user: me, loading: false });
  } catch (e) {
    if (e instanceof HttpError && e.status === 401) {
      clearSession(); // token hết hạn / không hợp lệ
    } else {
      setState({ user: state.user, loading: false });
    }
  }
}

function init() {
  if (initialized) return;
  initialized = true;
  void refresh();
}

async function login(body: LoginRequest): Promise<MeResponse> {
  const res = await authService.login(body);
  saveSession(res);
  return res.user;
}

async function register(body: RegisterRequest): Promise<MeResponse> {
  const res = await authService.register(body);
  saveSession(res);
  return res.user;
}

async function logout(): Promise<void> {
  try {
    await authService.logout();
  } catch {
    // JWT stateless: lỗi mạng khi logout không quan trọng, vẫn xoá phiên phía client
  } finally {
    clearSession();
  }
}

export function useAuth() {
  const snapshot = useSyncExternalStore(subscribe, () => state, () => SERVER_SNAPSHOT);
  useEffect(init, []);
  return { ...snapshot, login, register, logout, refresh };
}

/** Dùng ngoài React (vd trong service khác) khi cần biết user hiện tại. */
export const authStore = { getState: () => state, refresh, logout };
