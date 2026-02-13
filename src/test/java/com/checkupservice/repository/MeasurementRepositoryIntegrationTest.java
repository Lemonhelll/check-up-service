package com.checkupservice.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.checkupservice.domain.entity.AppUser;
import com.checkupservice.domain.entity.Measurement;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class MeasurementRepositoryIntegrationTest {

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private MeasurementRepository measurementRepository;

    @Test
    void shouldFailWhenSavingTwoMeasurementsForSameUserAndDate() {
        AppUser user = new AppUser();
        user.setId(UUID.randomUUID());
        user.setHeightCm(180);
        user.setAge(30);
        user.setTargetWeightKg(new BigDecimal("75.0"));
        userRepository.saveAndFlush(user);

        Measurement first = measurement(user, LocalDate.of(2026, 2, 10), "80.0");
        measurementRepository.saveAndFlush(first);

        Measurement duplicate = measurement(user, LocalDate.of(2026, 2, 10), "79.5");

        assertThatThrownBy(() -> measurementRepository.saveAndFlush(duplicate))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Measurement measurement(AppUser user, LocalDate date, String weight) {
        Measurement m = new Measurement();
        m.setId(UUID.randomUUID());
        m.setUser(user);
        m.setMeasurementDate(date);
        m.setWeightKg(new BigDecimal(weight));
        return m;
    }
}
