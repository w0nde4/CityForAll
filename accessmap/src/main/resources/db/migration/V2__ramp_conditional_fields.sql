-- V2 (#2): высота бордюра не нужна, если есть съезд на проезжую часть.
-- Условные поля (curb_height / ramp_width / angle_slant) проверяет сервис.

ALTER TABLE ramp ALTER COLUMN curb_height DROP NOT NULL;

-- Старые записи: при road_access = true высота бордюра не имеет смысла.
UPDATE ramp SET curb_height = NULL WHERE road_access = true;
