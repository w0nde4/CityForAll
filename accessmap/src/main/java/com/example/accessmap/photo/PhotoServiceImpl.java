package com.example.accessmap.photo;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.exception.ResourceNotFoundException;
import com.example.accessmap.photo.dto.PhotoMetadataResponse;
import com.example.accessmap.photo.dto.PhotoUploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PhotoServiceImpl implements PhotoService {

    /** Лимит фото на один объект. */
    private static final int MAX_PHOTOS_PER_OBJECT = 5;

    /** Лимит размера файла (дублирует spring.servlet.multipart, но с понятной ошибкой). */
    private static final long MAX_SIZE_BYTES = 10L * 1024 * 1024;

    private final PhotoRepository repository;
    private final PhotoStorage storage;

    public PhotoServiceImpl(PhotoRepository repository, PhotoStorage storage) {
        this.repository = repository;
        this.storage = storage;
    }

    @Override
    @Transactional
    public PhotoUploadResponse upload(MultipartFile file, String objectTypeRaw, Long objectId) {
        MapObjectType objectType = MapObjectType.fromSlug(objectTypeRaw);

        if (objectId == null) {
            throw invalid("object_id", "Не указан объект");
        }
        if (file == null || file.isEmpty()) {
            throw invalid("file", "Файл не передан");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw invalid("file", "Максимальный размер файла — 10 МБ");
        }
        if (repository.countByObjectTypeAndObjectId(objectType.slug(), objectId) >= MAX_PHOTOS_PER_OBJECT) {
            throw invalid("file", "К объекту можно прикрепить не больше " + MAX_PHOTOS_PER_OBJECT + " фото");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new UncheckedIOException("Не удалось прочитать файл", ex);
        }

        ImageType type = ImageType.detect(content);
        if (type == null) {
            throw invalid("file", "Поддерживаются только JPEG, PNG и WebP");
        }

        // Перекодирование вырезает EXIF (GPS, модель устройства). Для WebP
        // ImageIO не умеет — такой файл сохраняем как есть, но сигнатуру проверили.
        byte[] normalized = type == ImageType.WEBP ? content : stripMetadata(content, type);

        StoredPhoto stored = storage.save(normalized, type.extension());

        PhotoEntity entity = new PhotoEntity();
        entity.setObjectType(objectType.slug());
        entity.setObjectId(objectId);
        entity.setFileName(stored.fileName());
        entity.setContentType(type.contentType());
        entity.setSizeBytes(stored.sizeBytes());

        PhotoEntity saved = repository.save(entity);
        return new PhotoUploadResponse(saved.getId());
    }

    @Override
    public PhotoMetadataResponse get(Long id) {
        return toResponse(require(id));
    }

    @Override
    public Resource load(Long id) {
        return storage.load(require(id).getFileName());
    }

    @Override
    public List<PhotoMetadataResponse> list(String objectTypeRaw, Long objectId) {
        MapObjectType objectType = MapObjectType.fromSlug(objectTypeRaw);
        return repository.findByObjectTypeAndObjectIdOrderByIdAsc(objectType.slug(), objectId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        PhotoEntity entity = require(id);
        storage.delete(entity.getFileName());
        repository.delete(entity);
    }

    @Override
    @Transactional
    public void deleteByObject(String objectTypeRaw, Long objectId) {
        MapObjectType objectType = MapObjectType.fromSlug(objectTypeRaw);
        List<PhotoEntity> photos =
                repository.findByObjectTypeAndObjectIdOrderByIdAsc(objectType.slug(), objectId);
        for (PhotoEntity photo : photos) {
            storage.delete(photo.getFileName());
            repository.delete(photo);
        }
    }

    private PhotoEntity require(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Photo", id));
    }

    private PhotoMetadataResponse toResponse(PhotoEntity entity) {
        return new PhotoMetadataResponse(
                entity.getId(),
                entity.getObjectType(),
                entity.getObjectId(),
                entity.getContentType(),
                entity.getSizeBytes(),
                entity.getCreatedAt()
        );
    }

    private byte[] stripMetadata(byte[] content, ImageType type) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(content));
            if (image == null) {
                throw invalid("file", "Не удалось прочитать изображение");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            String format = type == ImageType.JPEG ? "jpg" : "png";
            if (!ImageIO.write(image, format, out)) {
                throw invalid("file", "Не удалось обработать изображение");
            }
            return out.toByteArray();
        } catch (IOException ex) {
            throw new UncheckedIOException("Не удалось обработать изображение", ex);
        }
    }

    private BusinessValidationException invalid(String field, String message) {
        return new BusinessValidationException(Map.of(field, message));
    }
}
