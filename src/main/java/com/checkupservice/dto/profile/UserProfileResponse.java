package com.checkupservice.dto.profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UserProfileResponse(
    UUID userId,
    String firstName,
    String lastName,
    LocalDate birthDate,
    Integer heightCm,
    Integer age,
    BigDecimal targetWeightKg
) {
}
