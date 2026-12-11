package com.example.accessmap.photo;

import org.springframework.core.io.Resource;

/**
 * Хранилище файлов. Интерфейс специально отделён от реализации: сейчас диск,
 * позже можно подменить на S3/MinIO без правок сервиса и контроллера.
 */
public interface PhotoStorage {

    StoredPhoto save(byte[] content, String extension);

    Resource load(String fileName);

    void delete(String fileName);
}
