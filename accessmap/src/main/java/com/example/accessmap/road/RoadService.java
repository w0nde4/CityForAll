package com.example.accessmap.road;

import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.road.dto.CreateRoadRequest;
import com.example.accessmap.road.dto.RoadResponse;

import java.util.List;

public interface RoadService {

    RoadResponse create(CreateRoadRequest request);

    /** Полная замена (PUT). */
    RoadResponse update(Long id, CreateRoadRequest request);

    RoadResponse getById(Long id);

    /** bbox == null — поведение прежнее (все точки). */
    List<RoadResponse> getAll(Bbox bbox);

    void delete(Long id);
}
