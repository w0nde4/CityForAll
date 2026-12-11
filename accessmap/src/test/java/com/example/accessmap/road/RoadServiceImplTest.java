package com.example.accessmap.road;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.geo.GeoPointFactory;
import com.example.accessmap.photo.PhotoService;
import com.example.accessmap.road.dto.CreateRoadRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RoadServiceImplTest {

    private RoadServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new RoadServiceImpl(
                mock(RoadRepository.class),
                new RoadMapper(new GeoPointFactory()),
                mock(PhotoService.class),
                mock(ApplicationEventPublisher.class)
        );
    }

    @Test
    void rejectsRailCrossingQualityWhenTramTracksIsFalse() {
        BusinessValidationException ex = assertThrows(
                BusinessValidationException.class,
                () -> service.create(request(false, null, 1L, false, null, null))
        );

        assertTrue(ex.getFieldErrors().containsKey("rail_crossing_quality"));
    }

    @Test
    void rejectsMissingRailCrossingQualityWhenTramTracksIsTrue() {
        BusinessValidationException ex = assertThrows(
                BusinessValidationException.class,
                () -> service.create(request(true, 20.0, null, false, null, null))
        );

        assertTrue(ex.getFieldErrors().containsKey("rail_crossing_quality"));
    }

    @Test
    void rejectsTrafficLightWithoutCountdownTimer() {
        BusinessValidationException ex = assertThrows(
                BusinessValidationException.class,
                () -> service.create(request(false, null, null, true, true, null))
        );

        assertTrue(ex.getFieldErrors().containsKey("countdown_timer"));
    }

    private CreateRoadRequest request(
            boolean tramTracks,
            Double railHeight,
            Long railCrossingQuality,
            boolean trafficLight,
            Boolean audible,
            Boolean countdown
    ) {
        return new CreateRoadRequest(
                53.2,
                50.1,
                2,
                1L,
                tramTracks,
                railHeight,
                railCrossingQuality,
                trafficLight,
                audible,
                countdown,
                null
        );
    }
}
