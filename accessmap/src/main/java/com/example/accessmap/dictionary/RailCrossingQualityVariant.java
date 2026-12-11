package com.example.accessmap.dictionary;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Справочник качества покрытия при переходе через рельсы.
 * Используется в road.rail_crossing_quality.
 */
@Entity
@Table(name = "rail_crossing_quality")
public class RailCrossingQualityVariant extends AbstractDictionaryEntity {
}
