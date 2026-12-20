package com.musicplatform.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = UserValidation.PASSWORD_MIN, max = UserValidation.PASSWORD_MAX) String newPassword) {
}
