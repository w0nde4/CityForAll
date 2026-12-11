package com.example.accessmap.ramp;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.exception.ResourceNotFoundException;
import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.photo.PhotoService;
import com.example.accessmap.ramp.dto.CreateRampRequest;
import com.example.accessmap.ramp.dto.RampResponse;
import com.example.accessmap.realtime.MapObjectChangedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class RampServiceImpl implements RampService {

    private static final String OBJECT_TYPE = "ramp";

    private final RampRepository repository;
    private final RampMapper mapper;
    private final PhotoService photoService;
    private final ApplicationEventPublisher publisher;

    public RampServiceImpl(
            RampRepository repository,
            RampMapper mapper,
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
    public RampResponse create(CreateRampRequest request) {
        validateConditionalFields(request);
        RampEntity saved = repository.save(mapper.toEntity(request));
        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "created", saved.getId()));
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RampResponse update(Long id, CreateRampRequest request) {
        RampEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ramp", id));

        validateConditionalFields(request);
        mapper.updateEntity(entity, request);
        RampEntity saved = repository.save(entity);
        // flush нужен до сборки ответа: @PreUpdate проставляет updatedAt только
        // в момент записи в БД, а не в момент save().
        repository.flush();

        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "updated", id));
        return mapper.toResponse(saved);
    }

    @Override
    public RampResponse getById(Long id) {
        return repository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Ramp", id));
    }

    @Override
    public List<RampResponse> getAll(Bbox bbox) {
        List<RampEntity> entities = bbox == null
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
            throw new ResourceNotFoundException("Ramp", id);
        }
        // FK нет — фото удаляем руками, иначе останутся висеть на диске.
        photoService.deleteByObject(OBJECT_TYPE, id);
        repository.deleteById(id);
        publisher.publishEvent(new MapObjectChangedEvent(OBJECT_TYPE, "deleted", id));
    }

    /**
     * Правила условных полей (issue #2):
     * road_access=true  → ramp_width/angle_slant обязательны, curb_height = null;
     * road_access=false → curb_height обязателен, ramp_width/angle_slant = null.
     */
    private void validateConditionalFields(CreateRampRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        if (request.roadAccess()) {
            if (request.rampWidth() == null) {
                errors.put("ramp_width", "Обязательно при road_access=true");
            }
            if (request.angleSlant() == null) {
                errors.put("angle_slant", "Обязательно при road_access=true");
            }
            if (request.curbHeight() != null) {
                errors.put("curb_height", "Должно быть null при road_access=true");
            }
        } else {
            if (request.curbHeight() == null) {
                errors.put("curb_height", "Обязательно при road_access=false");
            }
            if (request.rampWidth() != null) {
                errors.put("ramp_width", "Должно быть null при road_access=false");
            }
            if (request.angleSlant() != null) {
                errors.put("angle_slant", "Должно быть null при road_access=false");
            }
        }

        if (!errors.isEmpty()) {
            throw new BusinessValidationException(errors);
        }
    }
}
