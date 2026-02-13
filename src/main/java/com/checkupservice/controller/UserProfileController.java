package com.checkupservice.controller;

import com.checkupservice.dto.common.ApiResponse;
import com.checkupservice.dto.profile.UserProfileResponse;
import com.checkupservice.dto.profile.UserProfileUpsertRequest;
import com.checkupservice.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    @PutMapping("/{userId}/profile")
    @Operation(summary = "Create or update user profile")
    public ApiResponse<UserProfileResponse> upsertProfile(
        @PathVariable UUID userId,
        @Valid @RequestBody UserProfileUpsertRequest request
    ) {
        return ApiResponse.success(userProfileService.upsertProfile(userId, request));
    }

    @GetMapping("/{userId}/profile")
    @Operation(summary = "Get user profile")
    public ApiResponse<UserProfileResponse> getProfile(@PathVariable UUID userId) {
        return ApiResponse.success(userProfileService.getProfile(userId));
    }
}
