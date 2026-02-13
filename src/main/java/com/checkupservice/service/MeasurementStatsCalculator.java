package com.checkupservice.service;

import com.checkupservice.domain.entity.Measurement;
import com.checkupservice.dto.stats.AverageStatsResponse;
import com.checkupservice.dto.stats.DeltaStatsResponse;
import com.checkupservice.dto.stats.MeasurementPointResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MeasurementStatsCalculator {

    private final BmiCalculationService bmiCalculationService;

    public AverageStatsResponse calculateAverage(List<Measurement> measurements, int heightCm, LocalDate from, LocalDate to) {
        if (measurements.isEmpty()) {
            return new AverageStatsResponse(from, to, 0, null, null);
        }

        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal totalBmi = BigDecimal.ZERO;

        for (Measurement measurement : measurements) {
            totalWeight = totalWeight.add(measurement.getWeightKg());
            totalBmi = totalBmi.add(bmiCalculationService.calculate(measurement.getWeightKg(), heightCm));
        }

        BigDecimal count = BigDecimal.valueOf(measurements.size());
        BigDecimal avgWeight = totalWeight.divide(count, 1, RoundingMode.HALF_UP);
        BigDecimal avgBmi = totalBmi.divide(count, 2, RoundingMode.HALF_UP);

        return new AverageStatsResponse(from, to, measurements.size(), avgWeight, avgBmi);
    }

    public DeltaStatsResponse calculateDelta(List<Measurement> measurements, int heightCm, LocalDate from, LocalDate to) {
        if (measurements.isEmpty()) {
            return new DeltaStatsResponse(from, to, 0, null, null, null, null);
        }

        Measurement first = measurements.getFirst();
        Measurement last = measurements.getLast();

        BigDecimal firstBmi = bmiCalculationService.calculate(first.getWeightKg(), heightCm);
        BigDecimal lastBmi = bmiCalculationService.calculate(last.getWeightKg(), heightCm);

        BigDecimal weightDelta = last.getWeightKg().subtract(first.getWeightKg()).setScale(1, RoundingMode.HALF_UP);
        BigDecimal bmiDelta = lastBmi.subtract(firstBmi).setScale(2, RoundingMode.HALF_UP);

        MeasurementPointResponse firstPoint = new MeasurementPointResponse(
            first.getMeasurementDate(),
            first.getWeightKg().setScale(1, RoundingMode.HALF_UP),
            firstBmi
        );

        MeasurementPointResponse lastPoint = new MeasurementPointResponse(
            last.getMeasurementDate(),
            last.getWeightKg().setScale(1, RoundingMode.HALF_UP),
            lastBmi
        );

        return new DeltaStatsResponse(
            from,
            to,
            measurements.size(),
            weightDelta,
            bmiDelta,
            firstPoint,
            lastPoint
        );
    }
}
