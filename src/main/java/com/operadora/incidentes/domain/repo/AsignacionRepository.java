package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Asignacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.OffsetDateTime;

public interface AsignacionRepository extends JpaRepository<Asignacion, Long> {

    @Modifying
    @Query("update Asignacion a set a.active = false, a.desasignadoEn = :now where a.incidencia.id = :incidenciaId and a.active = true")
    int desactivarAsignaciones(@Param("incidenciaId") Long incidenciaId, @Param("now") OffsetDateTime now);
}
