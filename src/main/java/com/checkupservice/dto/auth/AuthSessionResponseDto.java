package com.checkupservice.dto.auth;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuthSessionResponseDto(
    UUID userId,
    String sessionToken,
    OffsetDateTime expiresAt,
    boolean hasProfile
) {
}
