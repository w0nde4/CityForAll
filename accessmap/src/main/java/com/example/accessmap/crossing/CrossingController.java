package com.example.accessmap.crossing;

import com.example.accessmap.common.geo.Bbox;
import com.example.accessmap.crossing.dto.CreateCrossingRequest;
import com.example.accessmap.crossing.dto.CrossingResponse;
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
@RequestMapping("/api/crossings")
public class CrossingController {

    private final CrossingService service;

    public CrossingController(CrossingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CrossingResponse create(@Valid @RequestBody CreateCrossingRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CrossingResponse update(@PathVariable Long id, @Valid @RequestBody CreateCrossingRequest request) {
        return service.update(id, request);
    }

    @GetMapping("/{id}")
    public CrossingResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping
    public List<CrossingResponse> getAll(@RequestParam(value = "bbox", required = false) String bbox) {
        return service.getAll(Bbox.parse(bbox));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
