package com.health.charting.controller;

import com.health.charting.dto.request.TemperatureChartRequest;
import com.health.charting.dto.response.TemperatureChartResponse;
import com.health.charting.service.TemperatureChartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.micrometer.core.annotation.Timed;
import io.opentelemetry.instrumentation.annotations.WithSpan;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * REST endpoint for body temperature chart data.
 * GET /api/v1/charts/body-temperature
 *
 * Returns pre-computed temperature aggregates for a user/granularity/range.
 * Empty list returned (not 404) when no data exists.
 * JWT validated; PHI access logged by service layer.
 * OTEL span emitted via @Timed.
 * TEST123PUB-28
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/charts")
@RequiredArgsConstructor
@Tag(name = "Temperature Charts", description = "Body temperature trend chart endpoints")
@SecurityRequirement(name = "bearerAuth")
public class TemperatureChartController {

    private final TemperatureChartService temperatureChartService;

    /**
     * GET /api/v1/charts/body-temperature
     *
     * @param userId      user whose data to query (must match JWT subject)
     * @param granularity DAILY | WEEKLY | MONTHLY
     * @param fromDate    inclusive start date
     * @param toDate      inclusive end date
     * @param deviceId    optional device source filter
     */
    @GetMapping("/body-temperature")
    @Operation(summary = "Get body temperature chart data (aggregates by granularity)")
    @io.opentelemetry.instrumentation.annotations.WithSpan("charting.temperature.query")
    @Timed(value = "charting.temperature.query", description = "Body temperature chart query duration")
    public ResponseEntity<TemperatureChartResponse> getTemperatureChart(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam @NotNull UUID userId,
            @RequestParam @NotBlank String granularity,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String deviceId) {

        // Verify caller owns the data
        UUID callerId = UUID.fromString(jwt.getSubject());
        if (!callerId.equals(userId)) {
            log.warn("TemperatureChartController: userId mismatch caller={} requested={}", callerId, userId);
            return ResponseEntity.status(403).build();
        }

        log.info("TemperatureChartController GET /body-temperature userId={} granularity={} from={} to={}",
                userId, granularity, fromDate, toDate);

        TemperatureChartRequest request = new TemperatureChartRequest(
                userId, granularity, fromDate, toDate, deviceId);

        TemperatureChartResponse response = temperatureChartService.getChartData(request);
        return ResponseEntity.ok(response);
    }
}

// Made with Bob

