package com.checkupservice.repository;

import com.checkupservice.domain.entity.Measurement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeasurementRepository extends JpaRepository<Measurement, UUID> {

    Optional<Measurement> findByUserIdAndMeasurementDate(UUID userId, LocalDate measurementDate);

    boolean existsByUserIdAndMeasurementDate(UUID userId, LocalDate measurementDate);

    long deleteByUserIdAndMeasurementDate(UUID userId, LocalDate measurementDate);

    List<Measurement> findAllByUserIdAndMeasurementDateBetweenOrderByMeasurementDateAsc(
        UUID userId,
        LocalDate from,
        LocalDate to
    );
}
