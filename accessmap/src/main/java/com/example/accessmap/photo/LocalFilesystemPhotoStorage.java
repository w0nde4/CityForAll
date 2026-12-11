package com.example.accessmap.photo;

import com.example.accessmap.common.exception.ResourceNotFoundException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Простейшее хранилище на диске: каталог из app.photos.dir, имена файлов —
 * UUID.ext. Оригинальное имя не используется (защита от path traversal).
 */
@Component
public class LocalFilesystemPhotoStorage implements PhotoStorage {

    private final Path baseDir;

    public LocalFilesystemPhotoStorage(@Value("${app.photos.dir:./data/photos}") String directory) {
        this.baseDir = Path.of(directory).toAbsolutePath().normalize();
    }

    @PostConstruct
    void init() {
        try {
            Files.createDirectories(baseDir);
        } catch (IOException ex) {
            throw new UncheckedIOException("Не удалось создать каталог для фото: " + baseDir, ex);
        }
    }

    @Override
    public StoredPhoto save(byte[] content, String extension) {
        String fileName = UUID.randomUUID() + "." + extension;
        Path target = resolve(fileName);
        try {
            Files.write(target, content);
        } catch (IOException ex) {
            throw new UncheckedIOException("Не удалось сохранить фото", ex);
        }
        return new StoredPhoto(fileName, content.length);
    }

    @Override
    public Resource load(String fileName) {
        Path target = resolve(fileName);
        if (!Files.isRegularFile(target)) {
            throw new ResourceNotFoundException("Photo", fileName);
        }
        return new FileSystemResource(target);
    }

    @Override
    public void delete(String fileName) {
        try {
            Files.deleteIfExists(resolve(fileName));
        } catch (IOException ex) {
            throw new UncheckedIOException("Не удалось удалить фото", ex);
        }
    }

    private Path resolve(String fileName) {
        Path target = baseDir.resolve(fileName).normalize();
        if (!target.startsWith(baseDir)) {
            throw new IllegalArgumentException("Недопустимое имя файла: " + fileName);
        }
        return target;
    }
}
