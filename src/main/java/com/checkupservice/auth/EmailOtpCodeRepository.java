package com.checkupservice.auth;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailOtpCodeRepository extends JpaRepository<EmailOtpCode, UUID> {

    Optional<EmailOtpCode> findFirstByEmailOrderByCreatedAtDesc(String email);

    long countByEmailAndCreatedAtAfter(String email, OffsetDateTime createdAtAfter);
}

