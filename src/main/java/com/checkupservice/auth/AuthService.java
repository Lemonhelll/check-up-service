package com.checkupservice.auth;

import com.checkupservice.dto.auth.AuthSessionResponseDto;
import com.checkupservice.dto.auth.EmailOtpRequestDto;
import com.checkupservice.dto.auth.EmailOtpVerifyDto;
import com.checkupservice.dto.auth.OtpRequestResponseDto;
import com.checkupservice.dto.auth.OtpVerifyDto;
import com.checkupservice.dto.auth.AppleSignInDto;
import com.checkupservice.exception.ResourceNotFoundException;
import com.checkupservice.exception.TooManyRequestsException;
import com.checkupservice.repository.AppUserRepository;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpCodeRepository otpCodeRepository;
    private final EmailOtpCodeRepository emailOtpCodeRepository;
    private final AuthUserRepository authUserRepository;
    private final AuthSessionRepository authSessionRepository;
    private final AppUserRepository appUserRepository;
    private final SmsSender smsSender;
    private final EmailSender emailSender;

    @Value("${app.auth.otp.ttl-seconds:300}")
    private long otpTtlSeconds;

    @Value("${app.auth.session.ttl-days:30}")
    private long sessionTtlDays;

    @Value("${app.auth.otp.debug-return-code:true}")
    private boolean debugReturnCode;

    @Value("${app.auth.otp.resend-interval-seconds:60}")
    private long otpResendIntervalSeconds;

    @Value("${app.auth.otp.max-requests-per-hour:5}")
    private long otpMaxRequestsPerHour;

    @Value("${app.auth.otp.max-verify-attempts:5}")
    private int otpMaxVerifyAttempts;

    @Transactional
    public OtpRequestResponseDto requestOtp(String phoneRaw) {
        String phone = normalizePhone(phoneRaw);
        OffsetDateTime now = OffsetDateTime.now();

        otpCodeRepository.findFirstByPhoneOrderByCreatedAtDesc(phone)
            .filter(last -> last.getCreatedAt().isAfter(now.minusSeconds(otpResendIntervalSeconds)))
            .ifPresent(last -> {
                throw new TooManyRequestsException("Повторный запрос кода возможен через минуту");
            });

        long requestsPerHour = otpCodeRepository.countByPhoneAndCreatedAtAfter(phone, now.minusHours(1));
        if (requestsPerHour >= otpMaxRequestsPerHour) {
            throw new TooManyRequestsException("Слишком много запросов кода. Попробуйте позже");
        }

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        OffsetDateTime expiresAt = now.plusSeconds(otpTtlSeconds);

        OtpCode otp = new OtpCode();
        otp.setId(UUID.randomUUID());
        otp.setPhone(phone);
        otp.setCode(code);
        otp.setAttempts(0);
        otp.setExpiresAt(expiresAt);
        otpCodeRepository.save(otp);

        smsSender.send(phone, "<#> Код подтверждения Сантиметр: " + code);

        return new OtpRequestResponseDto(phone, expiresAt, debugReturnCode ? code : null);
    }

    @Transactional
    public OtpRequestResponseDto requestEmailOtp(EmailOtpRequestDto request) {
        String email = normalizeEmail(request.email());
        OffsetDateTime now = OffsetDateTime.now();

        emailOtpCodeRepository.findFirstByEmailOrderByCreatedAtDesc(email)
            .filter(last -> last.getCreatedAt().isAfter(now.minusSeconds(otpResendIntervalSeconds)))
            .ifPresent(last -> {
                throw new TooManyRequestsException("Повторный запрос кода возможен через минуту");
            });

        long requestsPerHour = emailOtpCodeRepository.countByEmailAndCreatedAtAfter(email, now.minusHours(1));
        if (requestsPerHour >= otpMaxRequestsPerHour) {
            throw new TooManyRequestsException("Слишком много запросов кода. Попробуйте позже");
        }

        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        OffsetDateTime expiresAt = now.plusSeconds(otpTtlSeconds);

        EmailOtpCode otp = new EmailOtpCode();
        otp.setId(UUID.randomUUID());
        otp.setEmail(email);
        otp.setCode(code);
        otp.setAttempts(0);
        otp.setExpiresAt(expiresAt);
        emailOtpCodeRepository.save(otp);

        emailSender.send(
            email,
            "Код входа в Сантиметр",
            "Ваш код подтверждения: " + code + ". Код действует 5 минут."
        );

        return new OtpRequestResponseDto(email, expiresAt, debugReturnCode ? code : null);
    }

    @Transactional
    public AuthSessionResponseDto verifyOtp(OtpVerifyDto request) {
        String phone = normalizePhone(request.phone());
        String code = request.code().trim();

        OtpCode otp = otpCodeRepository.findFirstByPhoneOrderByCreatedAtDesc(phone)
            .orElseThrow(() -> new ResourceNotFoundException("OTP code not requested for this phone"));

        if (otp.getUsedAt() != null) {
            throw new IllegalArgumentException("OTP code already used");
        }
        if (otp.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("OTP code expired");
        }
        if (otp.getAttempts() >= otpMaxVerifyAttempts) {
            throw new IllegalArgumentException("Too many OTP attempts");
        }
        if (!otp.getCode().equals(code)) {
            otp.setAttempts(otp.getAttempts() + 1);
            otpCodeRepository.save(otp);
            throw new IllegalArgumentException("Invalid OTP code");
        }

        otp.setUsedAt(OffsetDateTime.now());
        otpCodeRepository.save(otp);

        AuthUser authUser = authUserRepository.findByPhone(phone)
            .orElseGet(() -> authUserRepository.save(createPhoneUser(phone)));

        return createSession(authUser);
    }

    @Transactional
    public AuthSessionResponseDto verifyEmailOtp(EmailOtpVerifyDto request) {
        String email = normalizeEmail(request.email());
        String code = request.code().trim();

        EmailOtpCode otp = emailOtpCodeRepository.findFirstByEmailOrderByCreatedAtDesc(email)
            .orElseThrow(() -> new ResourceNotFoundException("OTP code not requested for this email"));

        if (otp.getUsedAt() != null) {
            throw new IllegalArgumentException("OTP code already used");
        }
        if (otp.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("OTP code expired");
        }
        if (otp.getAttempts() >= otpMaxVerifyAttempts) {
            throw new IllegalArgumentException("Too many OTP attempts");
        }
        if (!otp.getCode().equals(code)) {
            otp.setAttempts(otp.getAttempts() + 1);
            emailOtpCodeRepository.save(otp);
            throw new IllegalArgumentException("Invalid OTP code");
        }

        otp.setUsedAt(OffsetDateTime.now());
        emailOtpCodeRepository.save(otp);

        AuthUser authUser = authUserRepository.findByEmail(email)
            .orElseGet(() -> authUserRepository.save(createEmailUser(email)));

        return createSession(authUser);
    }

    @Transactional
    public AuthSessionResponseDto signInWithApple(AppleSignInDto request) {
        String appleSubject = request.appleSubject().trim();
        if (appleSubject.isEmpty()) {
            throw new IllegalArgumentException("Apple subject is required");
        }
        String email = normalizeEmailNullable(request.email());

        AuthUser authUser = authUserRepository.findByAppleSubject(appleSubject).orElseGet(() -> {
            AuthUser created = new AuthUser();
            created.setId(UUID.randomUUID());
            created.setAppleSubject(appleSubject);
            created.setEmail(email);
            return authUserRepository.save(created);
        });

        if (email != null && (authUser.getEmail() == null || authUser.getEmail().isBlank())) {
            authUser.setEmail(email);
            authUser = authUserRepository.save(authUser);
        }

        return createSession(authUser);
    }

    @Transactional(readOnly = true)
    public AuthSession requireValidSession(String token) {
        AuthSession session = authSessionRepository.findBySessionToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Invalid session token"));

        if (session.getRevokedAt() != null || session.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("Session expired or revoked");
        }

        return session;
    }

    @Transactional
    public void logout(String token) {
        AuthSession session = authSessionRepository.findBySessionToken(token)
            .orElseThrow(() -> new IllegalArgumentException("Invalid session token"));
        session.setRevokedAt(OffsetDateTime.now());
        authSessionRepository.save(session);
    }

    private String normalizePhone(String phoneRaw) {
        String normalized = phoneRaw.replaceAll("[^0-9+]", "").trim();
        if (normalized.startsWith("8") && normalized.length() == 11) {
            normalized = "+7" + normalized.substring(1);
        }
        if (!normalized.startsWith("+")) {
            normalized = "+" + normalized;
        }
        if (normalized.length() < 11 || normalized.length() > 16) {
            throw new IllegalArgumentException("Invalid phone format");
        }
        return normalized;
    }

    private String normalizeEmail(String emailRaw) {
        String email = normalizeEmailNullable(emailRaw);
        if (email == null) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return email;
    }

    private String normalizeEmailNullable(String emailRaw) {
        if (emailRaw == null) {
            return null;
        }
        String email = emailRaw.trim().toLowerCase();
        if (email.isEmpty()) {
            return null;
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return email;
    }

    private AuthUser createPhoneUser(String phone) {
        AuthUser created = new AuthUser();
        created.setId(UUID.randomUUID());
        created.setPhone(phone);
        return created;
    }

    private AuthUser createEmailUser(String email) {
        AuthUser created = new AuthUser();
        created.setId(UUID.randomUUID());
        created.setEmail(email);
        return created;
    }

    private AuthSessionResponseDto createSession(AuthUser authUser) {
        authSessionRepository.revokeAllByUserId(authUser.getId(), OffsetDateTime.now());

        AuthSession session = new AuthSession();
        session.setId(UUID.randomUUID());
        session.setUserId(authUser.getId());
        session.setSessionToken(UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", ""));
        session.setExpiresAt(OffsetDateTime.now().plusDays(sessionTtlDays));
        authSessionRepository.save(session);

        boolean hasProfile = appUserRepository.existsById(authUser.getId());
        return new AuthSessionResponseDto(authUser.getId(), session.getSessionToken(), session.getExpiresAt(), hasProfile);
    }
}
