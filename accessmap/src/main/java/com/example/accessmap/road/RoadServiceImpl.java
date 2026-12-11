package com.example.accessmap.road;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.exception.ResourceNotFoundException;
import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.photo.PhotoService;
import com.example.accessmap.realtime.MapObjectChangedEvent;
import com.example.accessmap.road.dto.CreateRoadRequest;
import com.example.accessmap.road.dto.RoadResponse;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class RoadServiceImpl implements RoadService {

    private static final String OBJECT_TYPE = "road";

    private final RoadRepository repository;
    private final RoadMapper mapper;
    private final PhotoService photoService;
    private final ApplicationEventPublisher publisher;

    public RoadServiceImpl(
            RoadRepository repository,
            RoadMapper mapper,
            PhotoService photoService,
            ApplicationEventPublisher publisher
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.photoService = photoService;
        this.publisher = publisher;
    }

    @Override
    @Transactional
    public RoadResponse create(CreateRoadRequest request) {
        validateConditionalFields(request);
        RoadEntity saved = repository.save(mapper.toEntity(request));
        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "created", saved.getId()));
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RoadResponse update(Long id, CreateRoadRequest request) {
        RoadEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Road", id));

        validateConditionalFields(request);
        mapper.updateEntity(entity, request);
        RoadEntity saved = repository.save(entity);
        // flush нужен до сборки ответа: @PreUpdate проставляет updatedAt только
        // в момент записи в БД, а не в момент save().
        repository.flush();

        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "updated", id));
        return mapper.toResponse(saved);
    }

    @Override
    public RoadResponse getById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Road", id));
    }

    @Override
    public List<RoadResponse> getAll(Bbox bbox) {
        List<RoadEntity> entities = bbox == null
                ? repository.findAll()
                : repository.findWithinBbox(bbox.minLon(), bbox.minLat(), bbox.maxLon(), bbox.maxLat());

        return entities.stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Road", id);
        }
        photoService.deleteByObject(OBJECT_TYPE, id);
        repository.deleteById(id);
        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "deleted", id));
    }

    /**
     * Правила условных полей (issue #2 и #4):
     * tram_tracks=true  → rail_height и rail_crossing_quality обязательны;
     * tram_tracks=false → rail_crossing_quality должен быть null;
     * traffic_light=true → audible_traffic_light и countdown_timer обязательны.
     */
    private void validateConditionalFields(CreateRoadRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (request.tramTracks()) {
            if (request.railHeight() == null) {
                errors.put("rail_height", "Обязательно при tram_tracks=true");
            }
            if (request.railCrossingQuality() == null) {
                errors.put("rail_crossing_quality", "Обязательно при tram_tracks=true");
            }
        } else if (request.railCrossingQuality() != null) {
            errors.put("rail_crossing_quality", "Должно быть null при tram_tracks=false");
        }

        if (request.trafficLight()) {
            if (request.audibleTrafficLight() == null) {
                errors.put("audible_traffic_light", "Обязательно при traffic_light=true");
            }
            if (request.countdownTimer() == null) {
                errors.put("countdown_timer", "Обязательно при traffic_light=true");
            }
        }

        if (!errors.isEmpty()) {
            throw new BusinessValidationException(errors);
        }
    }
}
