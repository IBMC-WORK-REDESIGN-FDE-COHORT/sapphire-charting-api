package com.health.charting.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for the GET /charts/body-temperature endpoint.
 * Bound from query parameters by Spring MVC.
 * TEST123PUB-28
 */
public record TemperatureChartRequest(

        @NotNull
        UUID userId,

        /** Aggregation granularity: DAILY | WEEKLY | MONTHLY */
        @NotBlank
        @Pattern(regexp = "^(DAILY|WEEKLY|MONTHLY)$",
                 message = "granularity must be DAILY, WEEKLY, or MONTHLY")
        String granularity,

        @NotNull
        LocalDate fromDate,

        @NotNull
        LocalDate toDate,

        /** Optional: filter results to a single device source */
        String deviceId
) {}

// Made with Bob
