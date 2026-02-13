package com.checkupservice.controller;

import com.checkupservice.dto.common.ApiResponse;
import com.checkupservice.dto.stats.AverageStatsResponse;
import com.checkupservice.dto.stats.DeltaStatsResponse;
import com.checkupservice.service.MeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import java.time.LocalDate;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/{userId}/stats")
@RequiredArgsConstructor
public class StatsController {

    private final MeasurementService measurementService;

    @GetMapping("/average")
    @Operation(summary = "Get average weight and BMI for period")
    public ApiResponse<AverageStatsResponse> getAverageStats(
        @PathVariable UUID userId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ApiResponse.success(measurementService.getAverageStats(userId, from, to));
    }

    @GetMapping("/delta")
    @Operation(summary = "Get delta (last-first) for weight and BMI in period")
    public ApiResponse<DeltaStatsResponse> getDeltaStats(
        @PathVariable UUID userId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ApiResponse.success(measurementService.getDeltaStats(userId, from, to));
    }
}
