package com.health.charting.repository;

import com.health.charting.dto.response.TemperatureChartResponse.TemperatureAggregatePoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Repository for temperature_aggregates table.
 * Uses NamedParameterJdbcTemplate (consistent with existing charting-api pattern).
 * TEST123PUB-28
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class TemperatureAggregateRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    /**
     * Query pre-computed temperature aggregates for a user within a date range,
     * optionally filtered by device source.
     *
     * @param userId      owning user UUID
     * @param granularity DAILY | WEEKLY | MONTHLY
     * @param from        inclusive start date
     * @param to          inclusive end date
     * @param deviceId    optional device filter (null = all devices)
     * @return list of aggregate data points; empty list when no data exists (not an error)
     */
    public List<TemperatureAggregatePoint> findByUserIdAndGranularityAndPeriodRange(
            UUID userId,
            String granularity,
            LocalDate from,
            LocalDate to,
            String deviceId) {

        // deviceId is not stored on aggregates; filter param kept for API compatibility
        // (aggregates are per-user, not per-device in V2 schema)
        String sql = """
            SELECT period_start, period_end,
                   min_value, max_value, avg_value, unit, reading_count
            FROM temperature_aggregates
            WHERE user_id    = :userId
              AND granularity = :granularity
              AND period_start >= :from
              AND period_end   <= :to
            ORDER BY period_start ASC
            """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("userId",      userId)
                .addValue("granularity", granularity)
                .addValue("from",        from)
                .addValue("to",          to);

        List<TemperatureAggregatePoint> results = jdbcTemplate.query(sql, params, (rs, row) ->
                new TemperatureAggregatePoint(
                        rs.getDate("period_start").toLocalDate().toString(),
                        rs.getDate("period_end").toLocalDate().toString(),
                        rs.getDouble("min_value"),
                        rs.getDouble("max_value"),
                        rs.getDouble("avg_value"),
                        rs.getString("unit"),
                        rs.getInt("reading_count")
                )
        );

        log.info("TEMPERATURE_READ userId={} granularity={} from={} to={} resultCount={}",
                userId, granularity, from, to, results.size());

        return results;
    }
}

// Made with Bob
