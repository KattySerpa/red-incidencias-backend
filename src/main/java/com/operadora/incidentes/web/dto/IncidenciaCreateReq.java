package com.operadora.incidentes.web.dto;

import com.operadora.incidentes.domain.model.enums.TipoFalla;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidenciaCreateReq(
        @NotNull TipoFalla tipoFalla,
        @Size(max = 2000) String descripcion,
        @NotNull Long antenaId
) {}
