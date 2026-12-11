package com.example.accessmap.ramp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RampRepository extends JpaRepository<RampEntity, Long> {

    /**
     * Точки в видимой области карты. Использует GIST-индекс по location
     * (idx_ramp_location из V1).
     */
    @Query(value = """
            SELECT * FROM ramp
            WHERE location && ST_MakeEnvelope(:minLon, :minLat, :maxLon, :maxLat, 4326)
            """, nativeQuery = true)
    List<RampEntity> findWithinBbox(
            @Param("minLon") double minLon,
            @Param("minLat") double minLat,
            @Param("maxLon") double maxLon,
            @Param("maxLat") double maxLat
    );
}
