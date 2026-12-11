-- V5 (#5): комментарий к точке — общее поле для всех трёх типов объектов.

ALTER TABLE ramp     ADD COLUMN comment VARCHAR(1000);
ALTER TABLE road     ADD COLUMN comment VARCHAR(1000);
ALTER TABLE crossing ADD COLUMN comment VARCHAR(1000);
