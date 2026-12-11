package com.example.accessmap.crossing;

import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.crossing.dto.CreateCrossingRequest;
import com.example.accessmap.crossing.dto.CrossingResponse;

import java.util.List;

public interface CrossingService {

    CrossingResponse create(CreateCrossingRequest request);

    /** Полная замена (PUT). */
    CrossingResponse update(Long id, CreateCrossingRequest request);

    CrossingResponse getById(Long id);

    /** bbox == null — поведение прежнее (все точки). */
    List<CrossingResponse> getAll(Bbox bbox);

    void delete(Long id);
}
