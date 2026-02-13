package com.checkupservice.controller;

import com.checkupservice.dto.common.ApiResponse;
import com.checkupservice.dto.measurement.MeasurementCreateRequest;
import com.checkupservice.dto.measurement.MeasurementResponse;
import com.checkupservice.dto.stats.MeasurementPointResponse;
import com.checkupservice.service.MeasurementService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/{userId}")
@RequiredArgsConstructor
public class MeasurementController {

    private final MeasurementService measurementService;

    @PostMapping("/measurements")
    @Operation(summary = "Add daily weight measurement")
    public ApiResponse<MeasurementResponse> addMeasurement(
        @PathVariable UUID userId,
        @Valid @RequestBody MeasurementCreateRequest request
    ) {
        return ApiResponse.success(measurementService.addMeasurement(userId, request));
    }

    @PutMapping("/measurements/{date}")
    @Operation(summary = "Update measurement by date")
    public ApiResponse<MeasurementResponse> updateMeasurement(
        @PathVariable UUID userId,
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
        @Valid @RequestBody MeasurementCreateRequest request
    ) {
        return ApiResponse.success(measurementService.updateMeasurement(userId, date, request));
    }

    @GetMapping("/measurements")
    @Operation(summary = "Get measurements for period")
    public ApiResponse<List<MeasurementResponse>> getMeasurements(
        @PathVariable UUID userId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ApiResponse.success(measurementService.getMeasurements(userId, from, to));
    }

    @DeleteMapping("/measurements/{date}")
    @Operation(summary = "Delete measurement by date")
    public ApiResponse<Void> deleteMeasurement(
        @PathVariable UUID userId,
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        measurementService.deleteMeasurement(userId, date);
        return ApiResponse.success(null);
    }

    @GetMapping("/measurements/chart")
    @Operation(summary = "Get measurement points (date, weight, bmi) for chart")
    public ApiResponse<List<MeasurementPointResponse>> getMeasurementChart(
        @PathVariable UUID userId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ApiResponse.success(measurementService.getMeasurementPoints(userId, from, to));
    }
}
