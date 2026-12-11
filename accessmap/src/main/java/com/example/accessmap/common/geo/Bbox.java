package com.example.accessmap.common.geo;

import com.example.accessmap.common.exception.BusinessValidationException;

import java.util.Map;

/**
 * Прямоугольник видимой области карты: bbox=minLon,minLat,maxLon,maxLat.
 * Используется в GET /api/ramps?bbox=... и аналогах, чтобы не грузить всю базу.
 */
public record Bbox(double minLon, double minLat, double maxLon, double maxLat) {

    /** Разобрать строку из query-параметра. null/пусто → null (фильтра нет). */
    public static Bbox parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        String[] parts = raw.split(",");
        if (parts.length != 4) {
            throw invalid("bbox", "Ожидается 4 числа: minLon,minLat,maxLon,maxLat");
        }

        double minLon;
        double minLat;
        double maxLon;
        double maxLat;
        try {
            minLon = Double.parseDouble(parts[0].trim());
            minLat = Double.parseDouble(parts[1].trim());
            maxLon = Double.parseDouble(parts[2].trim());
            maxLat = Double.parseDouble(parts[3].trim());
        } catch (NumberFormatException ex) {
            throw invalid("bbox", "Координаты bbox должны быть числами");
        }

        if (!isValidLon(minLon) || !isValidLon(maxLon)
                || !isValidLat(minLat) || !isValidLat(maxLat)) {
            throw invalid("bbox", "Координаты выходят за допустимые пределы");
        }
        if (minLon >= maxLon || minLat >= maxLat) {
            throw invalid("bbox", "minLon/minLat должны быть меньше maxLon/maxLat");
        }

        return new Bbox(minLon, minLat, maxLon, maxLat);
    }

    private static boolean isValidLon(double value) {
        return value >= -180.0 && value <= 180.0;
    }

    private static boolean isValidLat(double value) {
        return value >= -90.0 && value <= 90.0;
    }

    private static BusinessValidationException invalid(String field, String message) {
        return new BusinessValidationException(Map.of(field, message));
    }
}
