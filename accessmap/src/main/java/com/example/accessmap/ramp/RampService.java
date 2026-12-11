package com.example.accessmap.ramp;

import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.ramp.dto.CreateRampRequest;
import com.example.accessmap.ramp.dto.RampResponse;

import java.util.List;

public interface RampService {

    RampResponse create(CreateRampRequest request);

    /** Полная замена (PUT). */
    RampResponse update(Long id, CreateRampRequest request);

    RampResponse getById(Long id);

    /** bbox == null — поведение прежнее (все точки). */
    List<RampResponse> getAll(Bbox bbox);

    void delete(Long id);
}
