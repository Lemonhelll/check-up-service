package com.checkupservice.dto.stats;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AverageStatsResponse(
    LocalDate from,
    LocalDate to,
    Integer measurementCount,
    BigDecimal averageWeightKg,
    BigDecimal averageBmi
) {
}
