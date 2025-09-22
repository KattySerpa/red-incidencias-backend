package com.operadora.incidentes.web.dto;

import jakarta.validation.constraints.NotNull;

public record AsignacionReq(
        @NotNull Long jefeId,
        @NotNull Long tecnicoId
) {}
