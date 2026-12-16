"use client";
// Owner: Tuan Anh · Contract: docs/api/README.md §4
import { useContext } from "react";
import { PlayerContext, type PlayerContextValue } from "@/providers/PlayerProvider";

export function usePlayer(): PlayerContextValue {
  const ctx = useContext(PlayerContext);
  if (ctx === null) {
    throw new Error(
      "usePlayer() must be used within a <PlayerProvider>. " +
        "Wrap your component tree with <Providers> from @/providers."
    );
  }
  return ctx;
}