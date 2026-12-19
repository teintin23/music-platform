package com.musicplatform.security;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/**
 * Minimal implementation of CurrentUserProvider.
 * 
 * This is a temporary implementation to unblock playback/chart modules.
 * Hoàng Anh will replace this with proper JWT-based implementation in S1-HA-03.
 * 
 * Current behavior:
 * - Reads user info from request attributes (set by JwtAuthenticationFilter)
 * - If not authenticated, returns a demo user for development
 * 
 * Owner: Tuấn Anh (temporary, will be replaced by Hoàng Anh)
 */
@Component
public class CurrentUserProviderImpl implements CurrentUserProvider {
    
    private static final CurrentUser DEMO_USER = new CurrentUser(1, "demo", "listener");
    
    @Override
    public CurrentUser require() {
        return find().orElseThrow(() -> 
            new ApiException(ErrorCode.UNAUTHORIZED, "Authentication required"));
    }
    
    @Override
    public Optional<CurrentUser> find() {
        HttpServletRequest request = getCurrentRequest();
        if (request == null) {
            return Optional.empty();
        }
        
        // Try to get user from request attributes (set by JWT filter)
        Object userIdAttr = request.getAttribute("userId");
        Object usernameAttr = request.getAttribute("username");
        Object roleAttr = request.getAttribute("role");
        
        if (userIdAttr != null && usernameAttr != null && roleAttr != null) {
            int userId = (int) userIdAttr;
            String username = (String) usernameAttr;
            String role = (String) roleAttr;
            return Optional.of(new CurrentUser(userId, username, role));
        }
        
        // Fallback: return demo user for development
        // This allows testing without JWT setup
        return Optional.of(DEMO_USER);
    }
    
    @Override
    public int requireArtist() {
        CurrentUser user = require();
        
        // In this system, artistId == userId
        // For now, assume user 1 (demo) is an artist
        // Hoàng Anh will implement proper artist validation in S1-HA-03
        if (user.id() == 1) {
            return user.id();
        }
        
        throw new ApiException(ErrorCode.NOT_AN_ARTIST, "User is not an artist");
    }
    
    @Override
    public void requireAdmin() {
        CurrentUser user = require();
        if (!user.isAdmin()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "Admin access required");
        }
    }
    
    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
