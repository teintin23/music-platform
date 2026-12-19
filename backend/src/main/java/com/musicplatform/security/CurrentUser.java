package com.musicplatform.security;

public record CurrentUser(int id, String username, String role) {
    
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }
    
    public boolean isArtist() {
        return "artist".equalsIgnoreCase(role);
    }
    
    public boolean isListener() {
        return "listener".equalsIgnoreCase(role);
    }
}