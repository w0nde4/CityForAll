package com.example.accessmap.photo;

/** Результат сохранения файла: имя на диске и фактический размер. */
public record StoredPhoto(String fileName, long sizeBytes) {
}
