package com.musicplatform.security;

public record CurrentUser(int id, String username, String role) {
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
}