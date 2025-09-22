package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Zona;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ZonaRepository extends JpaRepository<Zona, Long> {
}
