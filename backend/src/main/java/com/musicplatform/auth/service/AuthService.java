package com.musicplatform.auth.service;

import com.musicplatform.auth.dto.AuthResponse;
import com.musicplatform.auth.dto.LoginRequest;
import com.musicplatform.auth.dto.RegisterRequest;
import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.security.CurrentUser;
import com.musicplatform.security.JwtService;
import com.musicplatform.user.entity.AppUser;
import com.musicplatform.user.repository.AppUserRepository;
import com.musicplatform.user.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

/** Đăng ký / đăng nhập (spec 2.1, 4.1). Rules 2, 3. Tài khoản mới luôn là listener. */
@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder,
                       JwtService jwtService, UserService userService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userService = userService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = UserService.normalizeEmail(req.email());
        if (users.existsByUsernameIgnoreCase(req.username())) {
            throw new ApiException(ErrorCode.USERNAME_TAKEN);   // Rule 2
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ApiException(ErrorCode.EMAIL_TAKEN);      // Rule 2
        }
        AppUser user = new AppUser();
        user.setUsername(req.username());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));  // Rule 3
        user.setRole(CurrentUser.ROLE_LISTENER);
        users.save(user);
        return issue(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String key = req.usernameOrEmail().trim();
        AppUser user = (key.contains("@")
                ? users.findByEmailIgnoreCase(key)
                : users.findByUsernameIgnoreCase(key))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(ErrorCode.BAD_CREDENTIALS));
        return issue(user);
    }

    private AuthResponse issue(AppUser user) {
        JwtService.IssuedToken token = jwtService.issue(user.getUserId(), user.getUsername(), user.getRole());
        LocalDateTime expiresAt = LocalDateTime.ofInstant(token.expiresAt(), ZoneId.systemDefault());
        return new AuthResponse(token.token(), expiresAt, userService.toMe(user));
    }
}
