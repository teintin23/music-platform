package com.musicplatform.user.service;

import com.musicplatform.common.exception.ApiException;
import com.musicplatform.common.exception.ErrorCode;
import com.musicplatform.security.ArtistStatusLookup;
import com.musicplatform.user.dto.ChangePasswordRequest;
import com.musicplatform.user.dto.MeResponse;
import com.musicplatform.user.dto.UpdateMeRequest;
import com.musicplatform.user.entity.AppUser;
import com.musicplatform.user.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Tài khoản của chính mình (spec 4.1). Rules 2, 3. */
@Service
public class UserService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final ArtistStatusLookup artistStatus;

    public UserService(AppUserRepository users, PasswordEncoder passwordEncoder, ArtistStatusLookup artistStatus) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.artistStatus = artistStatus;
    }

    @Transactional(readOnly = true)
    public MeResponse me(int userId) {
        return toMe(requireUser(userId));
    }

    @Transactional
    public MeResponse update(int userId, UpdateMeRequest req) {
        AppUser user = requireUser(userId);
        if (req.username() != null && !req.username().equals(user.getUsername())) {
            if (users.existsByUsernameIgnoreCaseAndUserIdNot(req.username(), userId)) {
                throw new ApiException(ErrorCode.USERNAME_TAKEN);          // Rule 2
            }
            users.updateUsername(userId, req.username());
            user.setUsername(req.username());
        }
        if (req.email() != null) {
            String email = normalizeEmail(req.email());
            if (!email.equals(user.getEmail())) {
                if (users.existsByEmailIgnoreCaseAndUserIdNot(email, userId)) {
                    throw new ApiException(ErrorCode.EMAIL_TAKEN);         // Rule 2
                }
                users.updateEmail(userId, email);
                user.setEmail(email);
            }
        }
        return toMe(user);
    }

    @Transactional
    public void changePassword(int userId, ChangePasswordRequest req) {
        AppUser user = requireUser(userId);
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(ErrorCode.BAD_CREDENTIALS, "Current password is wrong");
        }
        users.updatePasswordHash(userId, passwordEncoder.encode(req.newPassword()));  // Rule 3
    }

    public MeResponse toMe(AppUser user) {
        Integer artistId = artistStatus.isArtist(user.getUserId()) ? user.getUserId() : null;
        return new MeResponse(user.getUserId(), user.getUsername(), user.getEmail(), user.getRole(),
                artistId, user.getCreatedTime());
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private AppUser requireUser(int userId) {
        return users.findById(userId).orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }
}
