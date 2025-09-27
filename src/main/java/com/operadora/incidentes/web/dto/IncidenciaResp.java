package com.operadora.incidentes.web.dto;

import com.operadora.incidentes.domain.model.Incidencia;
import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.model.enums.TipoFalla;
import org.hibernate.Hibernate;

import java.time.OffsetDateTime;

public record IncidenciaResp(
        Long id,
        String codigo,
        TipoFalla tipoFalla,
        String descripcion,
        EstadoIncidencia estado,
        Long creadoPorId,
        Long tecnicoAsignadoId,
        Long antenaId,
        String antenaCodigo,
        String antenaNombre,
        String zonaFull,
        OffsetDateTime horaInicio,
        OffsetDateTime horaCierre,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
    public static IncidenciaResp from(Incidencia i) {
        String antenaCodigo = null;
        String antenaNombre = null;
        String zonaFull = null;
        
        if (i.getAntena() != null && Hibernate.isInitialized(i.getAntena())) {
            antenaCodigo = i.getAntena().getCodigo();
            antenaNombre = i.getAntena().getNombre();
            
            // Construir zona completa: departamento/provincia/distrito
            if (i.getAntena().getZona() != null && Hibernate.isInitialized(i.getAntena().getZona())) {
                var zona = i.getAntena().getZona();
                zonaFull = zona.getDepartamento() + "/" + zona.getProvincia() + "/" + zona.getDistrito();
            }
        }
        
        return new IncidenciaResp(
                i.getId(),
                i.getCodigo(),
                i.getTipoFalla(),
                i.getDescripcion(),
                i.getEstado(),
                i.getCreadoPor() != null ? i.getCreadoPor().getId() : null,
                i.getTecnicoAsignado() != null ? i.getTecnicoAsignado().getId() : null,
                i.getAntena() != null ? i.getAntena().getId() : null,
                antenaCodigo,
                antenaNombre,
                zonaFull,
                i.getHoraInicio(),
                i.getHoraCierre(),
                i.getCreadoEn(),
                i.getActualizadoEn()
        );
    }
}
