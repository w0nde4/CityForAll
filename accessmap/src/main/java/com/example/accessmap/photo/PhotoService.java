package com.example.accessmap.photo;

import com.example.accessmap.photo.dto.PhotoMetadataResponse;
import com.example.accessmap.photo.dto.PhotoUploadResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PhotoService {

    PhotoUploadResponse upload(MultipartFile file, String objectType, Long objectId);

    PhotoMetadataResponse get(Long id);

    Resource load(Long id);

    List<PhotoMetadataResponse> list(String objectType, Long objectId);

    void delete(Long id);

    /** Удалить все фото объекта (вызывается при удалении ramp/road/crossing). */
    void deleteByObject(String objectType, Long objectId);
}
