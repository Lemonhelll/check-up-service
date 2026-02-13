package com.checkupservice.dto.common;

import java.time.Instant;

public record ApiError(
    String errorCode,
    String message,
    Object details,
    String path,
    Instant timestamp
) {
}
