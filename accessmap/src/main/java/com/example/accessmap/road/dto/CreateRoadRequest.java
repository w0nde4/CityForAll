package com.example.accessmap.road.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Тело POST/PUT /api/roads. Условные поля (rail_height, rail_crossing_quality,
 * audible_traffic_light, countdown_timer) проверяет RoadServiceImpl.
 */
public record CreateRoadRequest(

        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
        Double latitude,

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
        Double longitude,

        @NotNull @Min(0)
        Integer trafficLanes,

        @NotNull
        Long surfaceQuality,

        boolean tramTracks,
        Double railHeight,
        Long railCrossingQuality,

        boolean trafficLight,
        Boolean audibleTrafficLight,
        Boolean countdownTimer,

        @Size(max = 1000)
        String comment
) {
}
