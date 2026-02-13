package com.checkupservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class BmiCalculationService {

    public BigDecimal calculate(BigDecimal weightKg, int heightCm) {
        BigDecimal heightM = BigDecimal.valueOf(heightCm)
            .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        BigDecimal bmi = weightKg.divide(heightM.multiply(heightM), 4, RoundingMode.HALF_UP);
        return bmi.setScale(2, RoundingMode.HALF_UP);
    }
}
