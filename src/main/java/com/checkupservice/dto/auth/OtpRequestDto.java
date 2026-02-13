package com.checkupservice.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record OtpRequestDto(@NotBlank String phone) {
}
