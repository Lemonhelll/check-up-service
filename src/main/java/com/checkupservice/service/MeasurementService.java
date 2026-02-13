package com.checkupservice.service;

import com.checkupservice.domain.entity.AppUser;
import com.checkupservice.domain.entity.Measurement;
import com.checkupservice.dto.measurement.MeasurementCreateRequest;
import com.checkupservice.dto.measurement.MeasurementResponse;
import com.checkupservice.dto.stats.AverageStatsResponse;
import com.checkupservice.dto.stats.DeltaStatsResponse;
import com.checkupservice.dto.stats.MeasurementPointResponse;
import com.checkupservice.exception.DuplicateMeasurementException;
import com.checkupservice.exception.InvalidDateRangeException;
import com.checkupservice.exception.ResourceNotFoundException;
import com.checkupservice.repository.MeasurementRepository;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class MeasurementService {

    private final MeasurementRepository measurementRepository;
    private final UserProfileService userProfileService;
    private final BmiCalculationService bmiCalculationService;
    private final MeasurementStatsCalculator statsCalculator;

    @Transactional
    public MeasurementResponse addMeasurement(UUID userId, MeasurementCreateRequest request) {
        if (measurementRepository.existsByUserIdAndMeasurementDate(userId, request.date())) {
            throw new DuplicateMeasurementException(
                "Measurement for date " + request.date() + " already exists for userId=" + userId
            );
        }

        AppUser user = userProfileService.getUserOrThrow(userId);

        Measurement measurement = new Measurement();
        measurement.setId(UUID.randomUUID());
        measurement.setUser(user);
        measurement.setMeasurementDate(request.date());
        measurement.setWeightKg(request.weightKg().setScale(1, RoundingMode.HALF_UP));
        measurement.setNote(request.note());

        Measurement saved = measurementRepository.save(measurement);
        log.info("Measurement saved userId={} date={} weight={}", userId, saved.getMeasurementDate(), saved.getWeightKg());

        return toMeasurementResponse(saved, user.getHeightCm());
    }

    @Transactional
    public MeasurementResponse updateMeasurement(UUID userId, LocalDate originalDate, MeasurementCreateRequest request) {
        AppUser user = userProfileService.getUserOrThrow(userId);

        Measurement existing = measurementRepository
            .findByUserIdAndMeasurementDate(userId, originalDate)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Measurement for date " + originalDate + " not found for userId=" + userId
            ));

        if (!originalDate.equals(request.date())
            && measurementRepository.existsByUserIdAndMeasurementDate(userId, request.date())) {
            throw new DuplicateMeasurementException(
                "Measurement for date " + request.date() + " already exists for userId=" + userId
            );
        }

        existing.setMeasurementDate(request.date());
        existing.setWeightKg(request.weightKg().setScale(1, RoundingMode.HALF_UP));
        existing.setNote(request.note());

        Measurement saved = measurementRepository.save(existing);
        log.info("Measurement updated userId={} fromDate={} toDate={}", userId, originalDate, saved.getMeasurementDate());

        return toMeasurementResponse(saved, user.getHeightCm());
    }

    @Transactional(readOnly = true)
    public List<MeasurementResponse> getMeasurements(UUID userId, LocalDate from, LocalDate to) {
        validateRange(from, to);

        AppUser user = userProfileService.getUserOrThrow(userId);
        List<Measurement> measurements = measurementRepository
            .findAllByUserIdAndMeasurementDateBetweenOrderByMeasurementDateAsc(userId, from, to);

        return measurements.stream().map(m -> toMeasurementResponse(m, user.getHeightCm())).toList();
    }

    @Transactional(readOnly = true)
    public List<MeasurementPointResponse> getMeasurementPoints(UUID userId, LocalDate from, LocalDate to) {
        validateRange(from, to);

        AppUser user = userProfileService.getUserOrThrow(userId);
        return measurementRepository
            .findAllByUserIdAndMeasurementDateBetweenOrderByMeasurementDateAsc(userId, from, to)
            .stream()
            .map(m -> new MeasurementPointResponse(
                m.getMeasurementDate(),
                m.getWeightKg().setScale(1, RoundingMode.HALF_UP),
                bmiCalculationService.calculate(m.getWeightKg(), user.getHeightCm())
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public AverageStatsResponse getAverageStats(UUID userId, LocalDate from, LocalDate to) {
        validateRange(from, to);

        AppUser user = userProfileService.getUserOrThrow(userId);
        List<Measurement> measurements = measurementRepository
            .findAllByUserIdAndMeasurementDateBetweenOrderByMeasurementDateAsc(userId, from, to);

        return statsCalculator.calculateAverage(measurements, user.getHeightCm(), from, to);
    }

    @Transactional(readOnly = true)
    public DeltaStatsResponse getDeltaStats(UUID userId, LocalDate from, LocalDate to) {
        validateRange(from, to);

        AppUser user = userProfileService.getUserOrThrow(userId);
        List<Measurement> measurements = measurementRepository
            .findAllByUserIdAndMeasurementDateBetweenOrderByMeasurementDateAsc(userId, from, to);

        return statsCalculator.calculateDelta(measurements, user.getHeightCm(), from, to);
    }

    @Transactional
    public void deleteMeasurement(UUID userId, LocalDate date) {
        userProfileService.getUserOrThrow(userId);

        long deleted = measurementRepository.deleteByUserIdAndMeasurementDate(userId, date);
        if (deleted == 0) {
            throw new ResourceNotFoundException(
                "Measurement for date " + date + " not found for userId=" + userId
            );
        }

        log.info("Measurement deleted userId={} date={}", userId, date);
    }

    private void validateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new InvalidDateRangeException("from and to are required");
        }
        if (from.isAfter(to)) {
            throw new InvalidDateRangeException("from must be less than or equal to to");
        }
    }

    private MeasurementResponse toMeasurementResponse(Measurement measurement, int heightCm) {
        return new MeasurementResponse(
            measurement.getMeasurementDate(),
            measurement.getWeightKg().setScale(1, RoundingMode.HALF_UP),
            bmiCalculationService.calculate(measurement.getWeightKg(), heightCm),
            measurement.getNote()
        );
    }
}
