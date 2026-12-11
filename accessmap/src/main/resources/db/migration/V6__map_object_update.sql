-- V6 (#6): редактирование точек — кто и когда последний раз менял объект.

ALTER TABLE ramp     ADD COLUMN updated_at timestamptz, ADD COLUMN updated_by varchar(255);
ALTER TABLE road     ADD COLUMN updated_at timestamptz, ADD COLUMN updated_by varchar(255);
ALTER TABLE crossing ADD COLUMN updated_at timestamptz, ADD COLUMN updated_by varchar(255);
