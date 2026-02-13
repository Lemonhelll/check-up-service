package com.checkupservice.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AppleSignInDto(
    @NotBlank String appleSubject,
    @Email String email
) {
}

