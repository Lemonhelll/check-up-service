package com.checkupservice.service;

import com.checkupservice.domain.entity.AppUser;
import com.checkupservice.dto.profile.UserProfileResponse;
import com.checkupservice.dto.profile.UserProfileUpsertRequest;
import com.checkupservice.exception.ResourceNotFoundException;
import com.checkupservice.repository.AppUserRepository;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserProfileService {

    private final AppUserRepository userRepository;

    @Transactional
    public UserProfileResponse upsertProfile(UUID userId, UserProfileUpsertRequest request) {
        AppUser user = userRepository.findById(userId).orElseGet(() -> {
            AppUser created = new AppUser();
            created.setId(userId);
            return created;
        });

        user.setHeightCm(request.heightCm());
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setBirthDate(request.birthDate());
        user.setAge(calculateAge(request.birthDate()));
        user.setTargetWeightKg(request.targetWeightKg().setScale(1, RoundingMode.HALF_UP));

        AppUser saved = userRepository.save(user);
        log.info("User profile upserted for userId={}", userId);

        return new UserProfileResponse(
            saved.getId(),
            saved.getFirstName(),
            saved.getLastName(),
            saved.getBirthDate(),
            saved.getHeightCm(),
            saved.getAge(),
            saved.getTargetWeightKg()
        );
    }

    @Transactional(readOnly = true)
    public AppUser getUserOrThrow(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        AppUser user = getUserOrThrow(userId);
        return new UserProfileResponse(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getBirthDate(),
            user.getHeightCm(),
            user.getAge(),
            user.getTargetWeightKg()
        );
    }

    private int calculateAge(LocalDate birthDate) {
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("Age derived from birthDate must be in range 1..120");
        }
        return age;
    }
}
