package com.operadora.incidentes.web.dto;

import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.model.enums.TipoFalla;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

public record ReporteResumenResp(
        long totalIncidencias,
        Map<EstadoIncidencia, Long> porEstado,
        Map<TipoFalla, Long> porTipoFalla,
        Long mttrPromedioMinutos
) {
    public static ReporteResumenResp of(long total,
                                        Map<EstadoIncidencia, Long> porEstado,
                                        Map<TipoFalla, Long> porTipo,
                                        Long mttrMin) {
        // asegurar mapas con todas las llaves
        Map<EstadoIncidencia, Long> pe = new EnumMap<>(EstadoIncidencia.class);
        for (EstadoIncidencia e : EstadoIncidencia.values()) pe.put(e, porEstado.getOrDefault(e, 0L));
        Map<TipoFalla, Long> pt = new EnumMap<>(TipoFalla.class);
        for (TipoFalla t : TipoFalla.values()) pt.put(t, porTipo.getOrDefault(t, 0L));
        return new ReporteResumenResp(total, pe, pt, mttrMin);
    }
}
