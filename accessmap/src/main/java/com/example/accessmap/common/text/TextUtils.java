package com.example.accessmap.common.text;

/** Утилиты для текстовых полей. */
public final class TextUtils {

    private TextUtils() {
    }

    /**
     * Пустая строка и строка из пробелов сохраняются как null — так проще
     * отличать «комментарий не заполнен» от «заполнен пробелами».
     */
    public static String normalizeBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
