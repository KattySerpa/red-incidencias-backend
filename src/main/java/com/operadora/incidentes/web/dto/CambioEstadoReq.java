package com.operadora.incidentes.web.dto;

import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record CambioEstadoReq(
        @NotNull EstadoIncidencia nuevoEstado,
        OffsetDateTime horaInicio,
        OffsetDateTime horaCierre,
        String detalle
) {}
