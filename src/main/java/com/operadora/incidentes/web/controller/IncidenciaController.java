package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Incidencia;
import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.repo.IncidenciaRepository;
import com.operadora.incidentes.service.IncidenciaService;
import com.operadora.incidentes.web.dto.AsignacionReq;
import com.operadora.incidentes.web.dto.CambioEstadoReq;
import com.operadora.incidentes.web.dto.IncidenciaCreateReq;
import com.operadora.incidentes.web.dto.IncidenciaResp;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Comparator;

@RestController
@RequestMapping("/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService service;
    private final IncidenciaRepository repo;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenciaResp crear(@Valid @RequestBody IncidenciaCreateReq req,
                                @RequestParam Long usuarioCreadorId) {
        Incidencia i = service.crearIncidencia(req, usuarioCreadorId);
        return IncidenciaResp.from(i);
    }

    @PostMapping("/{id}/asignar")
    public IncidenciaResp asignar(@PathVariable Long id, @Valid @RequestBody AsignacionReq req) {
        var i = service.asignar(id, req.jefeId(), req.tecnicoId());
        return IncidenciaResp.from(i);
    }

    @PostMapping("/{id}/estado")
    public IncidenciaResp cambiarEstado(@PathVariable Long id,
                                        @RequestParam Long actorId,
                                        @Valid @RequestBody CambioEstadoReq req) {
        var i = service.cambiarEstado(id, actorId, req);
        return IncidenciaResp.from(i);
    }

    @GetMapping("/{id}")
    public IncidenciaResp obtener(@PathVariable Long id) {
        var i = repo.findById(id).orElseThrow();
        return IncidenciaResp.from(i);
    }

    @GetMapping
    public List<IncidenciaResp> listar(
            @RequestParam(required = false) EstadoIncidencia estado,
            @RequestParam(required = false) EstadoIncidencia excludeEstado,
            @RequestParam(required = false) Long zonaId,
            @RequestParam(required = false) Long tecnicoAsignadoId,
            @RequestParam(required = false) Long creadoPorId,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false, defaultValue = "20") Integer limit
    ) {
        var stream = repo.findAll().stream();
        if (estado != null) {
            stream = stream.filter(i -> i.getEstado() == estado);
        }
        if (excludeEstado != null) {
            stream = stream.filter(i -> i.getEstado() != excludeEstado);
        }
        if (zonaId != null) {
            stream = stream.filter(i -> i.getAntena() != null && i.getAntena().getZona() != null && i.getAntena().getZona().getId().equals(zonaId));
        }
        if (tecnicoAsignadoId != null) {
            stream = stream.filter(i -> i.getTecnicoAsignado() != null && i.getTecnicoAsignado().getId().equals(tecnicoAsignadoId));
        }
        if (creadoPorId != null) {
            stream = stream.filter(i -> i.getCreadoPor() != null && i.getCreadoPor().getId().equals(creadoPorId));
        }
        if (codigo != null && !codigo.isBlank()) {
            final String term = codigo.toLowerCase();
            stream = stream.filter(i -> i.getCodigo() != null && i.getCodigo().toLowerCase().contains(term));
        }
        // ordenar por creadoEn desc
        List<Incidencia> result = stream
                .sorted(Comparator.comparing(Incidencia::getCreadoEn, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(limit != null && limit > 0 ? limit : 20)
                .toList();
        return result.stream().map(IncidenciaResp::from).toList();
    }
}
