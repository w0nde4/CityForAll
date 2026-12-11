package com.example.accessmap.ramp.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Тело POST/PUT /api/ramps. Поля совпадают с RampEntity на фронте
 * (curb_height, road_access, walker_barrier, tactile_tile_condition,
 * ramp_width, angle_slant, comment).
 *
 * curb_height / ramp_width / angle_slant — условные: их обязательность
 * проверяет RampServiceImpl (BusinessValidationException → 400).
 */
public record CreateRampRequest(

        @NotNull @DecimalMin("-90.0") @DecimalMax("90.0")
        Double latitude,

        @NotNull @DecimalMin("-180.0") @DecimalMax("180.0")
        Double longitude,

        Long curbHeight,

        boolean roadAccess,
        boolean walkerBarrier,

        @NotNull
        Long tactileTileCondition,

        Double rampWidth,
        Double angleSlant,

        @Size(max = 1000)
        String comment
) {
}
