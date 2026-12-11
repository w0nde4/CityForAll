package com.example.accessmap.photo.dto;

import java.time.Instant;

public record PhotoMetadataResponse(
        Long id,
        String objectType,
        Long objectId,
        String contentType,
        long sizeBytes,
        Instant createdAt
) {
}
