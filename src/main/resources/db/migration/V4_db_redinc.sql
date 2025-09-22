-- Crear extensión citext para emails insensibles a mayúsculas/minúsculas
CREATE EXTENSION IF NOT EXISTS citext;

-- ============================
-- ENUMS
-- ============================
CREATE TYPE incident_status AS ENUM ('abierto','en_progreso','resuelto','cerrado');
CREATE TYPE failure_type    AS ENUM ('caida_total','baja_senal','intermitente');
CREATE TYPE user_role       AS ENUM ('tecnico','jefe','admin','visor');
CREATE TYPE evidence_type   AS ENUM ('imagen','pdf','log','otro');

-- ============================
-- ZONAS
-- ============================
CREATE TABLE zonas (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  departamento VARCHAR(100) NOT NULL,
  provincia VARCHAR(100),
  distrito VARCHAR(100),
  CONSTRAINT uniq_zona UNIQUE (departamento, provincia, distrito)
);

-- ============================
-- USUARIOS
-- ============================
CREATE TABLE usuarios (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  email CITEXT NOT NULL UNIQUE,
  rol user_role NOT NULL DEFAULT 'tecnico',
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  hash_password VARCHAR(255) NOT NULL,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================
-- ANTENAS
-- ============================
CREATE TABLE antenas (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  codigo VARCHAR(100) NOT NULL UNIQUE,   -- ej: "APURIMAC9910"
  nombre VARCHAR(200),
  lat NUMERIC(9,6) NOT NULL,
  lon NUMERIC(9,6) NOT NULL,
  zona_id BIGINT NOT NULL REFERENCES zonas(id),
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  instalado_en DATE,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_lat CHECK (lat BETWEEN -90 AND 90),
  CONSTRAINT chk_lon CHECK (lon BETWEEN -180 AND 180)
);
CREATE INDEX idx_antenas_zona ON antenas(zona_id);
CREATE INDEX idx_antenas_lat_lon ON antenas(lat, lon);

-- ============================
-- INCIDENCIAS
-- ============================
CREATE TABLE incidencias (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  codigo VARCHAR(50) UNIQUE,
  tipo_falla failure_type NOT NULL,
  descripcion TEXT,
  estado incident_status NOT NULL DEFAULT 'abierto',
  antena_id BIGINT NOT NULL REFERENCES antenas(id),
  assigned_user_id BIGINT REFERENCES usuarios(id),
  creado_por BIGINT NOT NULL REFERENCES usuarios(id),
  hora_inicio TIMESTAMPTZ,
  hora_cierre TIMESTAMPTZ,
  creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================
-- ASIGNACIONES
-- ============================
CREATE TABLE asignaciones (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  jefe_id BIGINT REFERENCES usuarios(id),
  tecnico_id BIGINT NOT NULL REFERENCES usuarios(id),
  asignado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  desasignado_en TIMESTAMPTZ,
  active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE UNIQUE INDEX uniq_asignacion_activa ON asignaciones(incidencia_id) WHERE active = true;

-- ============================
-- EVIDENCIAS
-- ============================
CREATE TABLE evidencias (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  url_archivo VARCHAR(255) NOT NULL,
  tipo evidence_type NOT NULL DEFAULT 'imagen',
  nombre_archivo VARCHAR(255),
  content_type VARCHAR(100),
  size_bytes BIGINT,
  comentario VARCHAR(255),
  subido_por BIGINT NOT NULL REFERENCES usuarios(id),
  subido_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================
-- BITÁCORA
-- ============================
CREATE TABLE bitacora (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
  accion VARCHAR(50) NOT NULL,
  detalle VARCHAR(250),
  fecha TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ============================
-- VISTA INCIDENTES CON MTTR
-- ============================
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

-- ============================
-- ÍNDICES ADICIONALES
-- ============================
CREATE INDEX idx_inc_estado ON incidencias(estado);
CREATE INDEX idx_inc_creado ON incidencias(creado_en);
CREATE INDEX idx_inc_antena ON incidencias(antena_id);

-- ============================
-- RELACIÓN USUARIO - ZONAS
-- ============================
CREATE TABLE usuario_zonas (
  usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  zona_id BIGINT NOT NULL REFERENCES zonas(id) ON DELETE CASCADE,
  PRIMARY KEY (usuario_id, zona_id)
);
