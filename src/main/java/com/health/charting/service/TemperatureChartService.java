package com.health.charting.service;

import com.health.charting.dto.request.TemperatureChartRequest;
import com.health.charting.dto.response.TemperatureChartResponse;
import com.health.charting.dto.response.TemperatureChartResponse.TemperatureAggregatePoint;
import com.health.charting.repository.TemperatureAggregateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for body temperature chart queries.
 * Queries pre-computed aggregates for the requested range.
 * Returns an empty list (not an error) when no data exists.
 * PHI access logged via TemperatureAggregateRepository.
 * TEST123PUB-28
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TemperatureChartService {

    private final TemperatureAggregateRepository repository;

    /**
     * Return aggregated temperature data for charting.
     * Empty list is a valid response (user has no readings in range).
     */
    public TemperatureChartResponse getChartData(TemperatureChartRequest request) {
        log.info("TemperatureChartService.getChartData userId={} granularity={} from={} to={} deviceId={}",
                request.userId(), request.granularity(), request.fromDate(), request.toDate(), request.deviceId());

        List<TemperatureAggregatePoint> data = repository.findByUserIdAndGranularityAndPeriodRange(
                request.userId(),
                request.granularity(),
                request.fromDate(),
                request.toDate(),
                request.deviceId()
        );

        log.info("Temperature chart data retrieved: {} points for userId={}", data.size(), request.userId());

        return new TemperatureChartResponse(
                request.userId().toString(),
                request.granularity(),
                request.fromDate().toString(),
                request.toDate().toString(),
                data
        );
    }
}

// Made with Bob
