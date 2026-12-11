package com.example.accessmap.ramp;

import com.example.accessmap.common.geo.GeoPointFactory;
import com.example.accessmap.common.text.TextUtils;
import com.example.accessmap.ramp.dto.CreateRampRequest;
import com.example.accessmap.ramp.dto.RampResponse;
import org.springframework.stereotype.Component;

@Component
public class RampMapper {

    private final GeoPointFactory geoPointFactory;

    public RampMapper(GeoPointFactory geoPointFactory) {
        this.geoPointFactory = geoPointFactory;
    }

    public RampEntity toEntity(CreateRampRequest request) {
        RampEntity entity = new RampEntity();
        apply(entity, request);
        return entity;
    }

    /** Полная замена полей при PUT (created_at / created_by не трогаем). */
    public void updateEntity(RampEntity entity, CreateRampRequest request) {
        apply(entity, request);
    }

    private void apply(RampEntity entity, CreateRampRequest request) {
        entity.setLocation(geoPointFactory.create(request.latitude(), request.longitude()));
        entity.setCurbHeight(request.curbHeight());
        entity.setRoadAccess(request.roadAccess());
        entity.setWalkerBarrier(request.walkerBarrier());
        entity.setTactileTileCondition(request.tactileTileCondition());
        entity.setRampWidth(request.rampWidth());
        entity.setAngleSlant(request.angleSlant());
        entity.setComment(TextUtils.normalizeBlank(request.comment()));
    }

    public RampResponse toResponse(RampEntity entity) {
        return new RampResponse(
                entity.getId(),
                geoPointFactory.latitude(entity.getLocation()),
                geoPointFactory.longitude(entity.getLocation()),
                entity.getCurbHeight(),
                entity.isRoadAccess(),
                entity.isWalkerBarrier(),
                entity.getTactileTileCondition(),
                entity.getRampWidth(),
                entity.getAngleSlant(),
                entity.getComment(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
