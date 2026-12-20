package com.musicplatform.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateMeRequest(
        @Pattern(regexp = UserValidation.USERNAME_REGEX, message = UserValidation.USERNAME_MESSAGE)
        String username,
        @Email @Size(max = 100)
        String email) {
}
