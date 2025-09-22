package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Evidencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {
    List<Evidencia> findByIncidenciaId(Long incidenciaId);
}
