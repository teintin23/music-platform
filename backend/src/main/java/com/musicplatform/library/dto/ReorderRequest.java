package com.musicplatform.library.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Đúng tập bài đang hiện trong playlist, theo thứ tự mới. */
public record ReorderRequest(@NotNull List<Integer> songIds) {
}
