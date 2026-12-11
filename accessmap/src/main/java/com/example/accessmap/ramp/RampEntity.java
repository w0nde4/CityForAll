package com.example.accessmap.ramp;

import com.example.accessmap.common.entity.MapObjectEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Съезд. Зеркало таблицы `ramp` из псевдоБД + общие поля MapObjectEntity
 * (location, createdAt, createdBy, comment, updatedAt, updatedBy).
 *
 * Поля точно совпадают с RampEntity на фронте (ramp.entity.ts) —
 * это сознательно: контракт фронта уже написан, бэк подстраивается под него.
 */
@Entity
@Table(name = "ramp")
@Getter
@Setter
public class RampEntity extends MapObjectEntity {

    /**
     * FK на curb_height. Обязателен только при road_access = false;
     * при наличии съезда на проезжую часть высота бордюра не нужна (V2).
     */
    @Column(name = "curb_height")
    private Long curbHeight;

    @Column(name = "road_access", nullable = false)
    private boolean roadAccess;

    @Column(name = "walker_barrier", nullable = false)
    private boolean walkerBarrier;

    /** FK на tactile_tile_condition (общий справочник с crossing, V3). */
    @Column(name = "tactile_tile_condition", nullable = false)
    private Long tactileTileCondition;

    /** Условное поле: null, если road_access == false. */
    @Column(name = "ramp_width")
    private Double rampWidth;

    /** Условное поле: null, если road_access == false. */
    @Column(name = "angle_slant")
    private Double angleSlant;
}
