package com.example.accessmap.realtime;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Поток изменений точек. Фронт подключается через EventSource("/api/events")
 * и после события дозапрашивает объект по id.
 */
@RestController
public class MapObjectEventsController {

    private final MapObjectEventBroadcaster broadcaster;

    public MapObjectEventsController(MapObjectEventBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @GetMapping(path = "/api/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events() {
        return broadcaster.subscribe();
    }
}
