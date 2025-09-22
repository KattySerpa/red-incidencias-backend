package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.time.OffsetDateTime;
import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    Optional<Incidencia> findByCodigo(String codigo);
    List<Incidencia> findByCreadoEnBetween(OffsetDateTime desde, OffsetDateTime hasta);
}
