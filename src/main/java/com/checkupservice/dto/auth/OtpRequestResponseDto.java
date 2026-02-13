package com.checkupservice.dto.auth;

import java.time.OffsetDateTime;

public record OtpRequestResponseDto(
    String phone,
    OffsetDateTime expiresAt,
    String debugCode
) {
}
