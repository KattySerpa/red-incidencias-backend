package com.operadora.incidentes.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record FiltrosReporteReq(
        @NotNull OffsetDateTime desde,
        @NotNull OffsetDateTime hasta
) {
}
