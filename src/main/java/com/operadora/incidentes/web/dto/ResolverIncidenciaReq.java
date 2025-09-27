package com.operadora.incidentes.web.dto;

import jakarta.validation.constraints.Size;

public record ResolverIncidenciaReq(
    @Size(max = 500, message = "Detalle no debe exceder 500 caracteres") 
    String detalle
) {}
