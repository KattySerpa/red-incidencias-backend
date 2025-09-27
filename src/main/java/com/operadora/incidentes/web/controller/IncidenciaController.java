package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Incidencia;
import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.repo.IncidenciaRepository;
import com.operadora.incidentes.service.IncidenciaService;
import com.operadora.incidentes.web.dto.AsignacionReq;
import com.operadora.incidentes.web.dto.AsignarReq;
import com.operadora.incidentes.web.dto.CambioEstadoReq;
import com.operadora.incidentes.web.dto.IncidenciaCreateReq;
import com.operadora.incidentes.web.dto.IncidenciaResp;
import com.operadora.incidentes.web.dto.ResolverIncidenciaReq;
import com.operadora.incidentes.web.dto.ReabrirIncidenciaReq;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.web.error.NotFoundException;
import com.operadora.incidentes.web.error.BadRequestException;

import java.util.List;
import java.util.Comparator;

@RestController
@RequestMapping("/api/incidencias")
@RequiredArgsConstructor
public class IncidenciaController {

    private final IncidenciaService service;
    private final IncidenciaRepository repo;
    private final UsuarioRepository usuarioRepo;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('TECNICO')")
    public IncidenciaResp crear(@Valid @RequestBody IncidenciaCreateReq req,
                                Authentication auth) {
        var usuario = usuarioRepo.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        Incidencia i = service.crearIncidencia(req, usuario.getId());
        return IncidenciaResp.from(i);
    }

    // Endpoint específico para JEFE: asignar técnico (solo si estado='abierto')
    @PutMapping("/{id}/asignar")
    @PreAuthorize("hasRole('JEFE')")
    public IncidenciaResp asignar(@PathVariable Long id, @Valid @RequestBody AsignarReq req,
                                  Authentication auth) {
        var incidencia = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Incidencia no encontrada"));
        if (incidencia.getEstado() != EstadoIncidencia.ABIERTO) {
            throw new BadRequestException("Solo se puede asignar incidencias en estado ABIERTO");
        }
        var jefe = usuarioRepo.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new NotFoundException("Jefe no encontrado"));
        var i = service.asignar(id, jefe.getId(), req.tecnico_id());
        return IncidenciaResp.from(i);
    }

    // Endpoint específico para TECNICO: resolver incidencia
    @PutMapping("/{id}/resolver")
    @PreAuthorize("hasRole('TECNICO')")
    public IncidenciaResp resolver(@PathVariable Long id, @Valid @RequestBody ResolverIncidenciaReq req,
                                   Authentication auth) {
        var incidencia = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Incidencia no encontrada"));
        var usuario = usuarioRepo.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        // Validar que el técnico sea el asignado (opcional según requisitos)
        if (incidencia.getTecnicoAsignado() != null && 
            !incidencia.getTecnicoAsignado().getId().equals(usuario.getId())) {
            throw new BadRequestException("Solo el técnico asignado puede resolver esta incidencia");
        }
        var cambioReq = new CambioEstadoReq(EstadoIncidencia.RESUELTO, null, null, req.detalle());
        var i = service.cambiarEstado(id, usuario.getId(), cambioReq);
        return IncidenciaResp.from(i);
    }

    // Endpoint específico para JEFE: reabrir incidencia
    @PutMapping("/{id}/reabrir")
    @PreAuthorize("hasRole('JEFE')")
    public IncidenciaResp reabrir(@PathVariable Long id, @Valid @RequestBody ReabrirIncidenciaReq req,
                                  Authentication auth) {
        var incidencia = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Incidencia no encontrada"));
        if (incidencia.getEstado() == EstadoIncidencia.ABIERTO) {
            throw new BadRequestException("No se puede reabrir una incidencia en estado ABIERTO");
        }
        var jefe = usuarioRepo.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new NotFoundException("Jefe no encontrado"));
        
        // Cambiar estado a EN_PROGRESO
        var cambioReq = new CambioEstadoReq(EstadoIncidencia.EN_PROGRESO, null, null, req.motivo());
        var i = service.cambiarEstado(id, jefe.getId(), cambioReq);
        
        // Reasignar técnico si se especifica
        if (req.tecnico_id() != null) {
            i = service.asignar(id, jefe.getId(), req.tecnico_id());
        }
        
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
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size
    ) {
        // Base query: if zonaId is provided, fetch incidencias by zona via repository to avoid lazy init in controller
        List<Incidencia> base = (zonaId != null)
                ? repo.findByAntena_Zona_Id(zonaId)
                : repo.findAll();
        var stream = base.stream();
        if (estado != null) {
            stream = stream.filter(i -> i.getEstado() == estado);
        }
        if (excludeEstado != null) {
            stream = stream.filter(i -> i.getEstado() != excludeEstado);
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
        // ordenar por creadoEn desc y aplicar paginación
        List<Incidencia> result = stream
                .sorted(Comparator.comparing(Incidencia::getCreadoEn, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .skip((long) page * size)
                .limit(size)
                .toList();
        return result.stream().map(IncidenciaResp::from).toList();
    }
}
