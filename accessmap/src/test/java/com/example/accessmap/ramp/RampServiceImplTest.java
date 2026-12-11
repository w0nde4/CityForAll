package com.example.accessmap.ramp;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.geo.GeoPointFactory;
import com.example.accessmap.photo.PhotoService;
import com.example.accessmap.ramp.dto.CreateRampRequest;
import com.example.accessmap.ramp.dto.RampResponse;
import com.example.accessmap.realtime.MapObjectChangedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RampServiceImplTest {

    private RampRepository repository;
    private ApplicationEventPublisher publisher;
    private RampServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(RampRepository.class);
        publisher = mock(ApplicationEventPublisher.class);

        service = new RampServiceImpl(
                repository,
                new RampMapper(new GeoPointFactory()),
                mock(PhotoService.class),
                publisher
        );
    }

    @Test
    void rejectsCurbHeightWhenRoadAccessIsTrue() {
        BusinessValidationException ex = assertThrows(
                BusinessValidationException.class,
                () -> service.create(request(true, 1L, 3.0, 5.0))
        );

        assertTrue(ex.getFieldErrors().containsKey("curb_height"));
    }

    @Test
    void rejectsMissingRampWidthWhenRoadAccessIsTrue() {
        BusinessValidationException ex = assertThrows(
                BusinessValidationException.class,
                () -> service.create(request(true, null, null, 5.0))
        );

        assertTrue(ex.getFieldErrors().containsKey("ramp_width"));
    }

    @Test
    void savesValidRampWithNullCurbHeight() {
        when(repository.save(any(RampEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RampResponse response = service.create(request(true, null, 3.0, 5.0));

        assertNull(response.curbHeight());
        assertEquals(1L, response.tactileTileCondition());
        assertNull(response.comment());
    }

    @Test
    void savesValidRampWithoutRoadAccess() {
        when(repository.save(any(RampEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RampResponse response = service.create(request(false, 2L, null, null));

        assertEquals(2L, response.curbHeight());
        assertNull(response.rampWidth());
    }

    @Test
    void publishesCreatedEvent() {
        when(repository.save(any(RampEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(request(false, 2L, null, null));

        verify(publisher).publishEvent(any(MapObjectChangedEvent.class));
    }

    private CreateRampRequest request(boolean roadAccess, Long curbHeight, Double rampWidth, Double angleSlant) {
        return new CreateRampRequest(
                53.2,
                50.1,
                curbHeight,
                roadAccess,
                true,
                1L,
                rampWidth,
                angleSlant,
                "  "
        );
    }
}
