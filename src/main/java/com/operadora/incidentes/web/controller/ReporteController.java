package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.service.ReporteService;
import com.operadora.incidentes.web.dto.FiltrosReporteReq;
import com.operadora.incidentes.web.dto.ReporteResumenResp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @PostMapping("/resumen")
    public ReporteResumenResp resumen(@Valid @RequestBody FiltrosReporteReq filtros) {
        return reporteService.resumen(filtros);
    }
}
