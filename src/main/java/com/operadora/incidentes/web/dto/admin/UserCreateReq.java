package com.operadora.incidentes.web.dto.admin;

import com.operadora.incidentes.domain.model.enums.RolUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserCreateReq(
        @NotBlank String nombre,
        @NotBlank @Email String email,
        @NotNull RolUsuario rol,
        @NotNull Boolean activo,
        @NotBlank String password
) {}


