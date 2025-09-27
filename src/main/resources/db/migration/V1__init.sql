-- =========================================================
-- Postgres 13+ recomendado
-- =========================================================

-- Extensiones
CREATE EXTENSION IF NOT EXISTS citext;


-- =========================================================
-- ZONAS
-- =========================================================
CREATE TABLE IF NOT EXISTS zonas (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  departamento VARCHAR(100) NOT NULL,
  provincia    VARCHAR(100),
  distrito     VARCHAR(100),
  CONSTRAINT uniq_zona UNIQUE (departamento, provincia, distrito)
);

-- =========================================================
-- USUARIOS
-- =========================================================
CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nombre         VARCHAR(150) NOT NULL,
  email          CITEXT NOT NULL UNIQUE,
  rol            VARCHAR(20) NOT NULL DEFAULT 'tecnico',
  activo         BOOLEAN NOT NULL DEFAULT TRUE,
  hash_password  VARCHAR(255) NOT NULL,
  creado_en      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_usuarios_rol
    CHECK (rol IN ('tecnico','jefe','admin','visor'))
);
CREATE INDEX IF NOT EXISTS idx_usuarios_email ON usuarios(email);

-- =========================================================
-- ANTENAS
-- =========================================================
CREATE TABLE IF NOT EXISTS antenas (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  codigo       VARCHAR(100) NOT NULL UNIQUE,   -- ej: "APURIMAC9910"
  nombre       VARCHAR(200),
  lat          NUMERIC(9,6) NOT NULL,
  lon          NUMERIC(9,6) NOT NULL,
  zona_id      BIGINT NOT NULL REFERENCES zonas(id),
  activo       BOOLEAN NOT NULL DEFAULT TRUE,
  instalado_en DATE,
  creado_en        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_ant_lat CHECK (lat BETWEEN -90 AND 90),
  CONSTRAINT chk_ant_lon CHECK (lon BETWEEN -180 AND 180)
);
CREATE INDEX IF NOT EXISTS idx_antenas_zona ON antenas(zona_id);
CREATE INDEX IF NOT EXISTS idx_antenas_lat_lon ON antenas(lat, lon);

-- =========================================================
-- INCIDENCIAS
-- =========================================================
CREATE TABLE IF NOT EXISTS incidencias (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  codigo           VARCHAR(50) UNIQUE,               -- si quieres autogenerar, ver función más abajo
  tipo_falla       VARCHAR(30)  NOT NULL,
  descripcion      TEXT,
  estado           VARCHAR(20)  NOT NULL DEFAULT 'abierto',
  antena_id        BIGINT NOT NULL REFERENCES antenas(id),
  assigned_user_id BIGINT REFERENCES usuarios(id),
  creado_por       BIGINT NOT NULL REFERENCES usuarios(id),
  hora_inicio      TIMESTAMPTZ,
  hora_cierre      TIMESTAMPTZ,
  creado_en        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  actualizado_en   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_inc_estado
    CHECK (estado IN ('abierto','en_progreso','resuelto','cerrado')),
  CONSTRAINT chk_inc_tipo_falla
    CHECK (tipo_falla IN ('caida_total','baja_senal','intermitente'))
);
CREATE INDEX IF NOT EXISTS idx_inc_estado  ON incidencias(estado);
CREATE INDEX IF NOT EXISTS idx_inc_creado  ON incidencias(creado_en);
CREATE INDEX IF NOT EXISTS idx_inc_antena  ON incidencias(antena_id);

-- =========================================================
-- ASIGNACIONES
-- =========================================================
CREATE TABLE IF NOT EXISTS asignaciones (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  incidencia_id  BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  jefe_id        BIGINT REFERENCES usuarios(id),
  tecnico_id     BIGINT NOT NULL REFERENCES usuarios(id),
  asignado_en    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  desasignado_en TIMESTAMPTZ,
  active         BOOLEAN NOT NULL DEFAULT TRUE
);
-- Solo una asignación activa por incidencia
CREATE UNIQUE INDEX IF NOT EXISTS uniq_asignacion_activa
  ON asignaciones(incidencia_id) WHERE active = true;

-- =========================================================
-- EVIDENCIAS
-- =========================================================
CREATE TABLE IF NOT EXISTS evidencias (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  url_archivo   VARCHAR(255) NOT NULL,
  tipo          VARCHAR(20) NOT NULL DEFAULT 'imagen',
  nombre_archivo VARCHAR(255),
  content_type  VARCHAR(100),
  size_bytes    BIGINT,
  comentario    VARCHAR(255),
  subido_por    BIGINT NOT NULL REFERENCES usuarios(id),
  subido_en     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_evidencias_tipo
    CHECK (tipo IN ('imagen','pdf','log','otro'))
);

-- =========================================================
-- BITÁCORA
-- =========================================================
CREATE TABLE IF NOT EXISTS bitacora (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  incidencia_id BIGINT NOT NULL REFERENCES incidencias(id) ON DELETE CASCADE,
  usuario_id    BIGINT NOT NULL REFERENCES usuarios(id),
  accion        VARCHAR(50) NOT NULL,
  detalle       VARCHAR(250),
  fecha         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- =========================================================
-- RELACIÓN USUARIO - ZONAS (many-to-many)
-- =========================================================
CREATE TABLE IF NOT EXISTS usuario_zonas (
  usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  zona_id    BIGINT NOT NULL REFERENCES zonas(id) ON DELETE CASCADE,
  PRIMARY KEY (usuario_id, zona_id)
);

-- =========================================================
-- VISTA v_incidentes (con datos de antena y MTTR en horas)
-- =========================================================
DROP VIEW IF EXISTS v_incidentes;
CREATE VIEW v_incidentes AS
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

-- =========================================================
-- TRIGGERS de updated_at (actualizado_en) para tablas con ese campo
-- =========================================================
CREATE OR REPLACE FUNCTION trg_set_updated_at()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
  NEW.actualizado_en := NOW();
  RETURN NEW;
END;
$$;

-- antenas.updated_at
DROP TRIGGER IF EXISTS set_updated_at_antenas ON antenas;
CREATE TRIGGER set_updated_at_antenas
BEFORE UPDATE ON antenas
FOR EACH ROW EXECUTE FUNCTION trg_set_updated_at();

-- incidencias.updated_at
DROP TRIGGER IF EXISTS set_updated_at_incidencias ON incidencias;
CREATE TRIGGER set_updated_at_incidencias
BEFORE UPDATE ON incidencias
FOR EACH ROW EXECUTE FUNCTION trg_set_updated_at();

-- =========================================================
-- (OPCIONAL) Generación automática de codigo en incidencias
-- Si al insertar 'codigo' viene NULL, se autogenera tipo INC-YYYYMMDD-<consecutivo>
-- =========================================================
CREATE SEQUENCE IF NOT EXISTS inc_codigo_seq;

CREATE OR REPLACE FUNCTION gen_inc_codigo()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
  seq BIGINT;
BEGIN
  IF NEW.codigo IS NULL OR NEW.codigo = '' THEN
    seq := nextval('inc_codigo_seq');
    NEW.codigo := 'INC-' || TO_CHAR(NOW(), 'YYYYMMDD') || '-' || seq::text;
  END IF;
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS set_codigo_incidencia ON incidencias;
CREATE TRIGGER set_codigo_incidencia
BEFORE INSERT ON incidencias
FOR EACH ROW EXECUTE FUNCTION gen_inc_codigo();

-- =========================================================
-- (OPCIONAL) Normalización de roles ANTES de checks (por si migras datos)
-- En un init limpio no es necesario, pero no estorba si alguien inserta mal.
-- =========================================================
CREATE OR REPLACE FUNCTION normalize_user_role()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
  IF NEW.rol ILIKE 'jefe_operaciones' THEN
    NEW.rol := 'jefe';
  END IF;
  NEW.rol := LOWER(NEW.rol);
  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_normalize_user_role_ins ON usuarios;
CREATE TRIGGER trg_normalize_user_role_ins
BEFORE INSERT ON usuarios
FOR EACH ROW EXECUTE FUNCTION normalize_user_role();

DROP TRIGGER IF EXISTS trg_normalize_user_role_upd ON usuarios;
CREATE TRIGGER trg_normalize_user_role_upd
BEFORE UPDATE OF rol ON usuarios
FOR EACH ROW EXECUTE FUNCTION normalize_user_role();

