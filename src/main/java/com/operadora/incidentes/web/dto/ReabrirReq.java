package com.operadora.incidentes.web.dto;

import jakarta.validation.constraints.Size;

public record ReabrirReq(
        Long tecnico_id,
        @Size(max = 500, message = "Motivo no debe exceder 500 caracteres")
        String motivo
) {
}