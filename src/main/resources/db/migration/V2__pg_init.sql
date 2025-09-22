-- PostgreSQL schema aligned with provided design
CREATE EXTENSION IF NOT EXISTS citext;

CREATE TYPE incident_status AS ENUM ('abierto','en_progreso','resuelto','cerrado');
CREATE TYPE failure_type    AS ENUM ('caida_total','baja_senal','intermitente');
CREATE TYPE user_role       AS ENUM ('tecnico','jefe','admin','visor');
CREATE TYPE evidence_type   AS ENUM ('imagen','pdf','log','otro');

CREATE TABLE zonas (
  id BIGSERIAL PRIMARY KEY,
  departamento TEXT NOT NULL,
  provincia TEXT,
  distrito TEXT
);

CREATE TABLE usuarios (
  id BIGSERIAL PRIMARY KEY,
  nombre TEXT NOT NULL,
  email CITEXT NOT NULL UNIQUE,
  rol user_role NOT NULL DEFAULT 'tecnico',
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  hash_password TEXT NOT NULL,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE SEQUENCE IF NOT EXISTS inc_codigo_seq;

CREATE TABLE incidencias (
  id BIGSERIAL PRIMARY KEY,
  codigo TEXT UNIQUE,
  tipo_falla failure_type NOT NULL,
  descripcion TEXT,
  estado incident_status NOT NULL DEFAULT 'abierto',
  site TEXT NOT NULL,
  lat NUMERIC(9,6) NOT NULL,
  lon NUMERIC(9,6) NOT NULL,
  zona_id BIGINT REFERENCES zonas(id),
  assigned_user_id BIGINT REFERENCES usuarios(id),
  creado_por BIGINT NOT NULL REFERENCES usuarios(id),
  hora_inicio TIMESTAMPTZ,
  hora_cierre TIMESTAMPTZ,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_lat CHECK (lat BETWEEN -90 AND 90),
  CONSTRAINT chk_lon CHECK (lon BETWEEN -180 AND 180)
);

CREATE TABLE asignaciones (
  id BIGSERIAL PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  jefe_id BIGINT REFERENCES usuarios(id),
  tecnico_id BIGINT NOT NULL REFERENCES usuarios(id),
  asignado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  desasignado_en TIMESTAMPTZ,
  active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX uniq_asignacion_activa ON asignaciones(incidencia_id) WHERE active = true;

CREATE TABLE evidencias (
  id BIGSERIAL PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  url_archivo TEXT NOT NULL,
  tipo evidence_type NOT NULL DEFAULT 'imagen',
  nombre_archivo TEXT,
  content_type TEXT,
  size_bytes BIGINT,
  comentario TEXT,
  subido_por BIGINT NOT NULL REFERENCES usuarios(id),
  subido_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE bitacora (
  id BIGSERIAL PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
  accion TEXT NOT NULL,
  detalle TEXT,
  fecha TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Vistas para reportes
CREATE OR REPLACE VIEW v_incidentes AS
SELECT i.*,
  CASE
    WHEN i.hora_cierre IS NOT NULL AND i.hora_inicio IS NOT NULL
    THEN EXTRACT(EPOCH FROM (i.hora_cierre - i.hora_inicio))/3600.0
    ELSE NULL END AS mttr_horas
FROM incidencias i;

CREATE INDEX idx_inc_estado ON incidencias(estado);
CREATE INDEX idx_inc_creado ON incidencias(creado_en);
