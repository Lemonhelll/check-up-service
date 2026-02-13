package com.checkupservice.dto.stats;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DeltaStatsResponse(
    LocalDate from,
    LocalDate to,
    Integer measurementCount,
    BigDecimal weightDeltaKg,
    BigDecimal bmiDelta,
    MeasurementPointResponse firstMeasurement,
    MeasurementPointResponse lastMeasurement
) {
}
