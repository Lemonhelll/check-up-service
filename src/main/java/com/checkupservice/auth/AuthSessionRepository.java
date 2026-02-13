package com.checkupservice.auth;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {

    Optional<AuthSession> findBySessionToken(String sessionToken);

    @Modifying
    @Query("update AuthSession s set s.revokedAt = :revokedAt where s.userId = :userId and s.revokedAt is null")
    void revokeAllByUserId(UUID userId, OffsetDateTime revokedAt);
}
