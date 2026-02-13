package com.checkupservice.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.checkupservice.domain.entity.Measurement;
import com.checkupservice.dto.stats.AverageStatsResponse;
import com.checkupservice.dto.stats.DeltaStatsResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MeasurementStatsCalculatorTest {

    private MeasurementStatsCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new MeasurementStatsCalculator(new BmiCalculationService());
    }

    @Test
    void shouldCalculateAverageStats() {
        List<Measurement> measurements = List.of(
            measurement(LocalDate.of(2026, 2, 1), "80.0"),
            measurement(LocalDate.of(2026, 2, 2), "79.0")
        );

        AverageStatsResponse result = calculator.calculateAverage(
            measurements,
            180,
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 2)
        );

        assertThat(result.measurementCount()).isEqualTo(2);
        assertThat(result.averageWeightKg()).isEqualByComparingTo("79.5");
        assertThat(result.averageBmi()).isEqualByComparingTo("24.54");
    }

    @Test
    void shouldCalculateDeltaStats() {
        List<Measurement> measurements = List.of(
            measurement(LocalDate.of(2026, 2, 1), "80.0"),
            measurement(LocalDate.of(2026, 2, 3), "78.5")
        );

        DeltaStatsResponse result = calculator.calculateDelta(
            measurements,
            180,
            LocalDate.of(2026, 2, 1),
            LocalDate.of(2026, 2, 3)
        );

        assertThat(result.measurementCount()).isEqualTo(2);
        assertThat(result.weightDeltaKg()).isEqualByComparingTo("-1.5");
        assertThat(result.bmiDelta()).isEqualByComparingTo("-0.46");
        assertThat(result.firstMeasurement().date()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(result.lastMeasurement().date()).isEqualTo(LocalDate.of(2026, 2, 3));
    }

    private Measurement measurement(LocalDate date, String weight) {
        Measurement measurement = new Measurement();
        measurement.setId(UUID.randomUUID());
        measurement.setMeasurementDate(date);
        measurement.setWeightKg(new BigDecimal(weight));
        return measurement;
    }
}
