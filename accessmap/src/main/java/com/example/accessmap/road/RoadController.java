package com.example.accessmap.road;

import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.road.dto.CreateRoadRequest;
import com.example.accessmap.road.dto.RoadResponse;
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

@RestController
@RequestMapping("/api/roads")
public class RoadController {

    private final RoadService service;

    public RoadController(RoadService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoadResponse create(@Valid @RequestBody CreateRoadRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public RoadResponse update(@PathVariable Long id, @Valid @RequestBody CreateRoadRequest request) {
        return service.update(id, request);
    }

    @GetMapping("/{id}")
    public RoadResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping
    public List<RoadResponse> getAll(@RequestParam(value = "bbox", required = false) String bbox) {
        return service.getAll(Bbox.parse(bbox));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
