package com.checkupservice.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmailOtpVerifyDto(
    @NotBlank @Email String email,
    @NotBlank String code
) {
}

