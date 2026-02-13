package com.checkupservice.dto.measurement;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MeasurementResponse(
    LocalDate date,
    BigDecimal weightKg,
    BigDecimal bmi,
    String note
) {
}
