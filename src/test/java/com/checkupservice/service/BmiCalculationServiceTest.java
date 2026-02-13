package com.checkupservice.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class BmiCalculationServiceTest {

    private final BmiCalculationService bmiCalculationService = new BmiCalculationService();

    @Test
    void shouldCalculateBmiWithTwoDecimals() {
        BigDecimal bmi = bmiCalculationService.calculate(new BigDecimal("80.0"), 180);

        assertThat(bmi).isEqualByComparingTo("24.69");
    }

    @Test
    void shouldCalculateBmiForSmallWeight() {
        BigDecimal bmi = bmiCalculationService.calculate(new BigDecimal("52.5"), 165);

        assertThat(bmi).isEqualByComparingTo("19.28");
    }
}
