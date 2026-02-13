package com.checkupservice.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record OtpVerifyDto(
    @NotBlank String phone,
    @NotBlank String code
) {
}
