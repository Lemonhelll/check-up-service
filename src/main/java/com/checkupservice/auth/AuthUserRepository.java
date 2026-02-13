package com.checkupservice.auth;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthUserRepository extends JpaRepository<AuthUser, UUID> {

    Optional<AuthUser> findByPhone(String phone);

    Optional<AuthUser> findByEmail(String email);

    Optional<AuthUser> findByAppleSubject(String appleSubject);
}
