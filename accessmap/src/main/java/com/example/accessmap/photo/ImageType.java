package com.example.accessmap.photo;

/**
 * Форматы, которые принимаем. Проверяем сигнатуру файла, а не только
 * Content-Type из заголовка: клиент может прислать что угодно.
 */
public enum ImageType {

    JPEG("jpg", "image/jpeg"),
    PNG("png", "image/png"),
    WEBP("webp", "image/webp");

    private final String extension;
    private final String contentType;

    ImageType(String extension, String contentType) {
        this.extension = extension;
        this.contentType = contentType;
    }

    public String extension() {
        return extension;
    }

    public String contentType() {
        return contentType;
    }

    /** null, если сигнатура не совпала ни с одним поддерживаемым форматом. */
    public static ImageType detect(byte[] data) {
        if (data == null || data.length < 12) {
            return null;
        }

        if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return JPEG;
        }

        if ((data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G'
                && (data[4] & 0xFF) == 0x0D && (data[5] & 0xFF) == 0x0A
                && (data[6] & 0xFF) == 0x1A && (data[7] & 0xFF) == 0x0A) {
            return PNG;
        }

        boolean riff = data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F';
        boolean webp = data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P';
        if (riff && webp) {
            return WEBP;
        }

        return null;
    }
}
