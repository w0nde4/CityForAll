package com.example.accessmap.crossing;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.exception.ResourceNotFoundException;
import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.crossing.dto.CreateCrossingRequest;
import com.example.accessmap.crossing.dto.CrossingResponse;
import com.example.accessmap.photo.PhotoService;
import com.example.accessmap.realtime.MapObjectChangedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class CrossingServiceImpl implements CrossingService {

    private static final String OBJECT_TYPE = "crossing";

    private final CrossingRepository repository;
    private final CrossingMapper mapper;
    private final PhotoService photoService;
    private final ApplicationEventPublisher publisher;

    public CrossingServiceImpl(
            CrossingRepository repository,
            CrossingMapper mapper,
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
    public CrossingResponse create(CreateCrossingRequest request) {
        validateConditionalFields(request);
        CrossingEntity saved = repository.save(mapper.toEntity(request));
        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "created", saved.getId()));
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CrossingResponse update(Long id, CreateCrossingRequest request) {
        CrossingEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Crossing", id));

        validateConditionalFields(request);
        mapper.updateEntity(entity, request);
        CrossingEntity saved = repository.save(entity);
        // flush нужен до сборки ответа: @PreUpdate проставляет updatedAt только
        // в момент записи в БД, а не в момент save().
        repository.flush();

        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "updated", id));
        return mapper.toResponse(saved);
    }

    @Override
    public CrossingResponse getById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Crossing", id));
    }

    @Override
    public List<CrossingResponse> getAll(Bbox bbox) {
        List<CrossingEntity> entities = bbox == null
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
            throw new ResourceNotFoundException("Crossing", id);
        }
        photoService.deleteByObject(OBJECT_TYPE, id);
        repository.deleteById(id);
        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "deleted", id));
    }

    /** issue #2: при lifting_platform = true поле platform_working обязательно. */
    private void validateConditionalFields(CreateCrossingRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (request.liftingPlatform() && request.platformWorking() == null) {
            errors.put("platform_working", "Обязательно при lifting_platform=true");
        }

        if (!errors.isEmpty()) {
            throw new BusinessValidationException(errors);
        }
    }
}
