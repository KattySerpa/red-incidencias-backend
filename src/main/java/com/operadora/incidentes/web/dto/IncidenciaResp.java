package com.operadora.incidentes.web.dto;

import com.operadora.incidentes.domain.model.Incidencia;
import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.model.enums.TipoFalla;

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
        OffsetDateTime horaInicio,
        OffsetDateTime horaCierre,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
    public static IncidenciaResp from(Incidencia i) {
        return new IncidenciaResp(
                i.getId(),
                i.getCodigo(),
                i.getTipoFalla(),
                i.getDescripcion(),
                i.getEstado(),
                i.getCreadoPor() != null ? i.getCreadoPor().getId() : null,
                i.getTecnicoAsignado() != null ? i.getTecnicoAsignado().getId() : null,
                i.getAntena() != null ? i.getAntena().getId() : null,
                i.getAntena() != null ? i.getAntena().getCodigo() : null,
                i.getHoraInicio(),
                i.getHoraCierre(),
                i.getCreadoEn(),
                i.getActualizadoEn()
        );
    }
}
