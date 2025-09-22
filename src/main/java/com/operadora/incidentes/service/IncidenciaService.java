package com.operadora.incidentes.service;

import com.operadora.incidentes.domain.model.Asignacion;
import com.operadora.incidentes.domain.model.Incidencia;
import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.repo.AsignacionRepository;
import com.operadora.incidentes.domain.repo.IncidenciaRepository;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.domain.repo.BitacoraRepository;
import com.operadora.incidentes.domain.repo.ZonaRepository;
import com.operadora.incidentes.domain.repo.AntenaRepository;
import com.operadora.incidentes.domain.model.Bitacora;
import com.operadora.incidentes.web.dto.CambioEstadoReq;
import com.operadora.incidentes.web.dto.IncidenciaCreateReq;
import com.operadora.incidentes.web.error.BadRequestException;
import com.operadora.incidentes.web.error.ForbiddenException;
import com.operadora.incidentes.web.error.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class IncidenciaService {

    private final IncidenciaRepository repo;
    private final UsuarioRepository usuarioRepo;
    private final AsignacionRepository asignRepo;
    private final BitacoraRepository bitacoraRepo;
    private final ZonaRepository zonaRepo; // puede quedar para otras features
    private final AntenaRepository antenaRepo;
    private final NotificationService notificationService;

    @Transactional
    public Incidencia crearIncidencia(IncidenciaCreateReq req, Long usuarioCreadorId) {
        var creador = usuarioRepo.getReferenceById(usuarioCreadorId);
        var i = new Incidencia();
        i.setCodigo(generarCodigo()); // INC-YYYYMM-00001
        i.setTipoFalla(req.tipoFalla());
        i.setDescripcion(req.descripcion());
        i.setEstado(EstadoIncidencia.ABIERTO);
        i.setCreadoPor(creador);
        // antena obligatoria según V4 schema
        var antena = antenaRepo.findById(req.antenaId()).orElseThrow(() -> new NotFoundException("Antena no encontrada"));
        i.setAntena(antena);
        i = repo.save(i);

        // Bitácora
        var bit = Bitacora.builder()
                .incidencia(i)
                .usuario(creador)
                .accion("CREAR")
                .detalle("Incidencia creada con estado ABIERTO")
                .build();
        bitacoraRepo.save(bit);

        // Notificación
        notificationService.enviarCreacionIncidencia(i.getCodigo(), antena.getCodigo());

        return i;
    }

    private String generarCodigo() {
        var now = OffsetDateTime.now();
        var yyyymm = now.getYear() + String.format("%02d", now.getMonthValue());
        // contador simple (en prod usa una tabla secuencia)
        long count = repo.count();
        return "INC-" + yyyymm + "-" + String.format("%05d", count + 1);
    }

    @Transactional
    public Incidencia asignar(Long incidenciaId, Long jefeId, Long tecnicoId) {
        var i = repo.findById(incidenciaId)
                .orElseThrow(() -> new NotFoundException("Incidencia no encontrada"));
        var tecnico = usuarioRepo.getReferenceById(tecnicoId);
        var jefe = jefeId != null ? usuarioRepo.getReferenceById(jefeId) : null;

        // cerrar asignaciones activas
        asignRepo.desactivarAsignaciones(i.getId(), OffsetDateTime.now());

        // nueva asignación activa
        var a = new Asignacion();
        a.setIncidencia(i);
        a.setTecnico(tecnico);
        a.setJefe(jefe);
        a.setActive(true);
        asignRepo.save(a);

        i.setTecnicoAsignado(tecnico);
        // regla: para pasar a EN_PROGRESO debe estar asignada
        if (i.getEstado() == EstadoIncidencia.ABIERTO) {
            i.setEstado(EstadoIncidencia.EN_PROGRESO);
        }

        // Bitácora
        var actor = jefe != null ? jefe : tecnico;
        var bit = Bitacora.builder()
                .incidencia(i)
                .usuario(actor)
                .accion("ASIGNAR")
                .detalle("Asignado a tecnico " + tecnico.getUsername())
                .build();
        bitacoraRepo.save(bit);

        // Notificación
        notificationService.enviarAsignacionIncidencia(i.getCodigo(), tecnico.getUsername());

        return i;
    }

    @Transactional
    public Incidencia cambiarEstado(Long incidenciaId, Long actorId, CambioEstadoReq req) {
        var i = repo.findById(incidenciaId)
                .orElseThrow(() -> new NotFoundException("Incidencia no encontrada"));
        var nuevo = req.nuevoEstado();
        var actual = i.getEstado();

        // Validar flujo
        if (actual == EstadoIncidencia.ABIERTO && nuevo != EstadoIncidencia.EN_PROGRESO)
            throw new BadRequestException("ABIERTO -> EN_PROGRESO es la única transición válida");

        if (actual == EstadoIncidencia.EN_PROGRESO && nuevo != EstadoIncidencia.RESUELTO)
            throw new BadRequestException("EN_PROGRESO -> RESUELTO es la única transición válida");

        if (actual == EstadoIncidencia.RESUELTO && nuevo != EstadoIncidencia.CERRADO)
            throw new BadRequestException("RESUELTO -> CERRADO es la única transición válida");

        if (actual == EstadoIncidencia.CERRADO)
            throw new BadRequestException("Una incidencia cerrada no puede cambiar de estado");

        // Regla: solo el técnico asignado puede EN_PROGRESO -> RESUELTO
        if (actual == EstadoIncidencia.EN_PROGRESO && nuevo == EstadoIncidencia.RESUELTO) {
            if (i.getTecnicoAsignado() == null || !i.getTecnicoAsignado().getId().equals(actorId)) {
                throw new ForbiddenException("Solo el técnico asignado puede marcar como RESUELTO");
            }
        }

        // Regla: cierre requiere hora_inicio y hora_cierre
        if (nuevo == EstadoIncidencia.CERRADO) {
            if (req.horaInicio() == null || req.horaCierre() == null) {
                throw new BadRequestException("Para cerrar: horaInicio y horaCierre son obligatorias");
            }
            i.setHoraInicio(req.horaInicio());
            i.setHoraCierre(req.horaCierre());
        } else {
            // si viene horaInicio en transiciones anteriores, se puede registrar
            if (req.horaInicio() != null && i.getHoraInicio() == null) i.setHoraInicio(req.horaInicio());
        }

        i.setEstado(nuevo);

        // Bitácora
        var actor = usuarioRepo.getReferenceById(actorId);
        var bit = Bitacora.builder()
                .incidencia(i)
                .usuario(actor)
                .accion("CAMBIAR_ESTADO")
                .detalle("Estado: " + actual + " -> " + nuevo)
                .build();
        bitacoraRepo.save(bit);
        return i;
    }
}
