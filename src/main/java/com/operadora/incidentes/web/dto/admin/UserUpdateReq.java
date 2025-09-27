package com.operadora.incidentes.web.dto.admin;

import com.operadora.incidentes.domain.model.enums.RolUsuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserUpdateReq(
        @NotBlank String nombre,
        @NotNull RolUsuario rol,
        @NotNull Boolean activo
) {}


