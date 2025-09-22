package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Bitacora;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {
    List<Bitacora> findByIncidenciaIdOrderByFechaDesc(Long incidenciaId);
    List<Bitacora> findByUsuarioIdAndFechaBetweenOrderByFechaDesc(Long usuarioId, OffsetDateTime desde, OffsetDateTime hasta);
}
