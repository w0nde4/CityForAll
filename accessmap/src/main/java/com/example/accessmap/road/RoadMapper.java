package com.example.accessmap.road;

import com.example.accessmap.common.geo.GeoPointFactory;
import com.example.accessmap.common.text.TextUtils;
import com.example.accessmap.road.dto.CreateRoadRequest;
import com.example.accessmap.road.dto.RoadResponse;
import org.springframework.stereotype.Component;

@Component
public class RoadMapper {

    private final GeoPointFactory geoPointFactory;

    public RoadMapper(GeoPointFactory geoPointFactory) {
        this.geoPointFactory = geoPointFactory;
    }

    public RoadEntity toEntity(CreateRoadRequest request) {
        RoadEntity entity = new RoadEntity();
        apply(entity, request);
        return entity;
    }

    /** Полная замена полей при PUT (created_at / created_by не трогаем). */
    public void updateEntity(RoadEntity entity, CreateRoadRequest request) {
        apply(entity, request);
    }

    private void apply(RoadEntity entity, CreateRoadRequest request) {
        entity.setLocation(geoPointFactory.create(request.latitude(), request.longitude()));
        entity.setTrafficLanes(request.trafficLanes());
        entity.setSurfaceQuality(request.surfaceQuality());
        entity.setTramTracks(request.tramTracks());
        entity.setRailHeight(request.railHeight());
        entity.setRailCrossingQuality(request.railCrossingQuality());
        entity.setTrafficLight(request.trafficLight());
        entity.setAudibleTrafficLight(request.audibleTrafficLight());
        entity.setCountdownTimer(request.countdownTimer());
        entity.setComment(TextUtils.normalizeBlank(request.comment()));
    }

    public RoadResponse toResponse(RoadEntity entity) {
        return new RoadResponse(
                entity.getId(),
                geoPointFactory.latitude(entity.getLocation()),
                geoPointFactory.longitude(entity.getLocation()),
                entity.getTrafficLanes(),
                entity.getSurfaceQuality(),
                entity.isTramTracks(),
                entity.getRailHeight(),
                entity.getRailCrossingQuality(),
                entity.isTrafficLight(),
                entity.getAudibleTrafficLight(),
                entity.getCountdownTimer(),
                entity.getComment(),
                entity.getCreatedAt(),
                entity.getCreatedBy(),
                entity.getUpdatedAt(),
                entity.getUpdatedBy()
        );
    }
}
