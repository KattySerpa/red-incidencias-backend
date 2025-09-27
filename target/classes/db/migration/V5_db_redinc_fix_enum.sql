-- Align DB schema with JPA EnumType.STRING mapping by converting enum columns to VARCHAR
-- This avoids PostgreSQL enum casting issues when Hibernate sends VARCHAR values

-- Drop dependent view to allow column type change
DROP VIEW IF EXISTS v_incidentes;

-- Change incidencias.estado from custom type incident_status to VARCHAR(20)
ALTER TABLE incidencias
  ALTER COLUMN estado TYPE VARCHAR(20) USING estado::text;

-- Change incidencias.tipo_falla from custom type failure_type to VARCHAR(30)
ALTER TABLE incidencias
  ALTER COLUMN tipo_falla TYPE VARCHAR(30) USING tipo_falla::text;

-- Optionally, you can keep the old PostgreSQL enum types; they may be used elsewhere.
-- If you are sure they are unused, you could drop them in a later migration.
-- DROP TYPE IF EXISTS incident_status;
-- DROP TYPE IF EXISTS failure_type;

-- Recreate view v_incidentes (same definition as in V4, now referencing updated column types)
CREATE OR REPLACE VIEW v_incidentes AS
SELECT i.*,
       a.codigo AS antena_codigo,
       a.lat    AS antena_lat,
       a.lon    AS antena_lon,
       a.zona_id AS antena_zona_id,
       CASE
         WHEN i.hora_cierre IS NOT NULL AND i.hora_inicio IS NOT NULL
         THEN EXTRACT(EPOCH FROM (i.hora_cierre - i.hora_inicio))/3600.0
         ELSE NULL
       END AS mttr_horas
FROM incidencias i
LEFT JOIN antenas a ON a.id = i.antena_id;

-- Constraints and indexes (idempotent)
ALTER TABLE usuarios ADD CONSTRAINT IF NOT EXISTS uq_usuarios_email UNIQUE (email);
ALTER TABLE usuarios ALTER COLUMN activo SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_usuarios_email ON usuarios (email);
