package com.musicplatform.catalog.service;

/** Từ khoá → mẫu ILIKE, với '!' là ký tự escape để %, _ trong từ khoá chỉ là chữ thường. */
final class LikePattern {

    private LikePattern() {
    }

    static String contains(String keyword) {
        return keyword == null || keyword.isBlank() ? "%" : "%" + escape(keyword) + "%";
    }

    static String startsWith(String keyword) {
        return escape(keyword) + "%";
    }

    private static String escape(String keyword) {
        return keyword.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
