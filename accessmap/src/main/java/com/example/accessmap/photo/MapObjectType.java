package com.example.accessmap.photo;

import com.example.accessmap.common.exception.BusinessValidationException;

import java.util.Map;

/** Тип объекта, к которому можно прикрепить фото. */
public enum MapObjectType {

    RAMP("ramp"),
    ROAD("road"),
    CROSSING("crossing");

    private final String slug;

    MapObjectType(String slug) {
        this.slug = slug;
    }

    public String slug() {
        return slug;
    }

    public static MapObjectType fromSlug(String raw) {
        if (raw != null) {
            for (MapObjectType type : values()) {
                if (type.slug.equalsIgnoreCase(raw.trim())) {
                    return type;
                }
            }
        }
        throw new BusinessValidationException(
                Map.of("object_type", "Допустимые значения: ramp, road, crossing")
        );
    }
}
