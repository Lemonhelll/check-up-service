package com.checkupservice.controller;

import com.checkupservice.auth.AuthService;
import com.checkupservice.dto.auth.AuthSessionResponseDto;
import com.checkupservice.dto.auth.OtpRequestDto;
import com.checkupservice.dto.auth.OtpRequestResponseDto;
import com.checkupservice.dto.auth.OtpVerifyDto;
import com.checkupservice.dto.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/otp/request")
    @Operation(summary = "Request SMS OTP code")
    public ApiResponse<OtpRequestResponseDto> requestOtp(@Valid @RequestBody OtpRequestDto request) {
        return ApiResponse.success(authService.requestOtp(request.phone()));
    }

    @PostMapping("/otp/verify")
    @Operation(summary = "Verify OTP and create session")
    public ApiResponse<AuthSessionResponseDto> verifyOtp(@Valid @RequestBody OtpVerifyDto request) {
        return ApiResponse.success(authService.verifyOtp(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout current session")
    public ApiResponse<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        String token = authorization.replace("Bearer ", "").trim();
        authService.logout(token);
        return ApiResponse.success(null);
    }
}
