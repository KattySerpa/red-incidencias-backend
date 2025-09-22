-- Add zona_id to incidencias if it doesn't exist
ALTER TABLE IF EXISTS incidencias
  ADD COLUMN IF NOT EXISTS zona_id BIGINT REFERENCES zonas(id);

-- Create join table for many-to-many Usuario-Zona if it doesn't exist
CREATE TABLE IF NOT EXISTS usuario_zonas (
  usuario_id BIGINT NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
  zona_id BIGINT NOT NULL REFERENCES zonas(id) ON DELETE CASCADE,
  PRIMARY KEY (usuario_id, zona_id)
);
