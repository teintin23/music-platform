package com.musicplatform.auth.dto;

import com.musicplatform.user.dto.UserValidation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Pattern(regexp = UserValidation.USERNAME_REGEX, message = UserValidation.USERNAME_MESSAGE)
        String username,
        @NotBlank @Email @Size(max = 100)
        String email,
        @NotBlank @Size(min = UserValidation.PASSWORD_MIN, max = UserValidation.PASSWORD_MAX)
        String password) {
}
