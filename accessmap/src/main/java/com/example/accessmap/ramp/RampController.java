package com.example.accessmap.ramp;

import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.ramp.dto.CreateRampRequest;
import com.example.accessmap.ramp.dto.RampResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Путь "/api/ramps" — совпадает с тем, что уже зашито во фронте:
 * baseUrl "/api" + RAMP_ENDPOINT "/ramps" (ramp.repository.ts).
 */
@RestController
@RequestMapping("/api/ramps")
public class RampController {

    private final RampService service;

    public RampController(RampService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RampResponse create(@Valid @RequestBody CreateRampRequest request) {
        return service.create(request);
    }

    /** Полная замена: фронт присылает всю форму, PATCH не нужен. */
    @PutMapping("/{id}")
    public RampResponse update(@PathVariable Long id, @Valid @RequestBody CreateRampRequest request) {
        return service.update(id, request);
    }

    @GetMapping("/{id}")
    public RampResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    /** bbox=minLon,minLat,maxLon,maxLat — только точки в видимой области. */
    @GetMapping
    public List<RampResponse> getAll(@RequestParam(value = "bbox", required = false) String bbox) {
        return service.getAll(Bbox.parse(bbox));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
