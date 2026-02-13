package com.checkupservice.dto.stats;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeasurementPointResponse(
    LocalDate date,
    BigDecimal weightKg,
    BigDecimal bmi
) {
}
