package com.example.accessmap.crossing;

import com.example.accessmap.common.exception.BusinessValidationException;
import com.example.accessmap.common.geo.GeoPointFactory;
import com.example.accessmap.crossing.dto.CreateCrossingRequest;
import com.example.accessmap.crossing.dto.CrossingResponse;
import com.example.accessmap.photo.PhotoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CrossingServiceImplTest {

    private CrossingRepository repository;
    private CrossingServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(CrossingRepository.class);
        service = new CrossingServiceImpl(
                repository,
                new CrossingMapper(new GeoPointFactory()),
                mock(PhotoService.class),
                mock(ApplicationEventPublisher.class)
        );
    }

    @Test
    void rejectsLiftingPlatformWithoutWorkingFlag() {
        BusinessValidationException ex = assertThrows(
                BusinessValidationException.class,
                () -> service.create(request(true, null))
        );

        assertTrue(ex.getFieldErrors().containsKey("platform_working"));
    }

    @Test
    void acceptsLiftingPlatformWithWorkingFlag() {
        when(repository.save(any(CrossingEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CrossingResponse response = assertDoesNotThrow(() -> service.create(request(true, true)));

        assertEquals(Boolean.TRUE, response.platformWorking());
    }

    private CreateCrossingRequest request(boolean liftingPlatform, Boolean platformWorking) {
        return new CreateCrossingRequest(
                53.2,
                50.1,
                1L,
                1L,
                true,
                liftingPlatform,
                platformWorking,
                true,
                true,
                true,
                true,
                1L,
                null
        );
    }
}
