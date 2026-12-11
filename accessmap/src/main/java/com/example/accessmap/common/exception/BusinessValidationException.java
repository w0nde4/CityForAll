package com.example.accessmap.common.exception;

import java.util.Map;

/**
 * Ошибка бизнес-валидации: данные синтаксически корректны, но нарушают
 * правила условных полей (например, road_access=true и непустой curb_height).
 *
 * Наружу превращается в 400 с тем же ApiError.fieldErrors, что и @Valid.
 */
public class BusinessValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public BusinessValidationException(Map<String, String> fieldErrors) {
        super("Request validation failed");
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
