package com.example.accessmap.ramp.dto;

import java.time.Instant;

/**
 * Ответ наружу. Отдаём все поля сразу: они нужны для списка точек на карте,
 * редактирования и истории правок.
 */
public record RampResponse(
        Long id,
        double latitude,
        double longitude,
        Long curbHeight,
        boolean roadAccess,
        boolean walkerBarrier,
        Long tactileTileCondition,
        Double rampWidth,
        Double angleSlant,
        String comment,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy
) {
}
