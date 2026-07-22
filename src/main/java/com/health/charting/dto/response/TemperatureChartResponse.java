package com.health.charting.dto.response;

import java.util.List;

/**
 * Response DTO for GET /charts/body-temperature.
 * Returns a list of pre-computed aggregates for the requested range.
 * An empty list (not an error) is returned when no data exists.
 * TEST123PUB-28
 */
public record TemperatureChartResponse(
        String userId,
        String granularity,
        String fromDate,
        String toDate,
        List<TemperatureAggregatePoint> data
) {
    /**
     * A single aggregate data point within the chart response.
     */
    public record TemperatureAggregatePoint(
            String periodStart,
            String periodEnd,
            double minValue,
            double maxValue,
            double avgValue,
            String unit,
            int readingCount
    ) {}
}

// Made with Bob
