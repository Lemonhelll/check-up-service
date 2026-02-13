package com.checkupservice.dto.profile;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UserProfileUpsertRequest(
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotNull @Past LocalDate birthDate,
    @NotNull @Min(50) @Max(250) Integer heightCm,
    @NotNull @DecimalMin("20.0") @DecimalMax("400.0") @Digits(integer = 3, fraction = 2) BigDecimal targetWeightKg
) {
}
