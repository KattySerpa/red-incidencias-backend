package com.operadora.incidentes.service;

import com.operadora.incidentes.domain.model.Incidencia;
import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.model.enums.TipoFalla;
import com.operadora.incidentes.domain.repo.IncidenciaRepository;
import com.operadora.incidentes.web.dto.FiltrosReporteReq;
import com.operadora.incidentes.web.dto.ReporteResumenResp;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final IncidenciaRepository incidenciaRepository;

    public ReporteResumenResp resumen(FiltrosReporteReq filtros) {
        List<Incidencia> lista = incidenciaRepository.findByCreadoEnBetween(filtros.desde(), filtros.hasta());
        long total = lista.size();

        Map<EstadoIncidencia, Long> porEstado = new EnumMap<>(EstadoIncidencia.class);
        Map<TipoFalla, Long> porTipo = new EnumMap<>(TipoFalla.class);

        for (Incidencia i : lista) {
            porEstado.merge(i.getEstado(), 1L, Long::sum);
            porTipo.merge(i.getTipoFalla(), 1L, Long::sum);
        }

        // MTTR promedio (en minutos) para incidencias que tienen inicio y cierre
        long sumMin = 0L;
        long countMttr = 0L;
        for (Incidencia i : lista) {
            if (i.getHoraInicio() != null && i.getHoraCierre() != null) {
                long minutes = Duration.between(i.getHoraInicio(), i.getHoraCierre()).toMinutes();
                if (minutes >= 0) {
                    sumMin += minutes;
                    countMttr++;
                }
            }
        }
        Long mttrProm = (countMttr > 0) ? Math.round((double) sumMin / countMttr) : null;

        return ReporteResumenResp.of(total, porEstado, porTipo, mttrProm);
    }
}
