-- V3 (#3): у съезда вместо boolean tactile_tile — справочник tactile_tile_condition
-- (он уже используется у crossing). BREAKING: меняется контракт API.

ALTER TABLE ramp ADD COLUMN tactile_tile_condition bigint REFERENCES tactile_tile_condition(id);

-- true -> «есть, корректная укладка», false -> «нет».
-- Допущение: старые данные не различали корректную и некорректную укладку.
UPDATE ramp r
SET tactile_tile_condition = (
    SELECT t.id
    FROM tactile_tile_condition t
    WHERE t.variant = CASE
        WHEN r.tactile_tile THEN 'есть, корректная укладка'
        ELSE 'нет'
    END
);

ALTER TABLE ramp ALTER COLUMN tactile_tile_condition SET NOT NULL;
ALTER TABLE ramp DROP COLUMN tactile_tile;
