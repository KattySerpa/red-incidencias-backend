package com.operadora.incidentes.web.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarReq(
        @NotNull(message = "Técnico ID es requerido")
        Long tecnico_id
) {
}