package com.operadora.incidentes.web.dto.admin;

import jakarta.validation.constraints.NotBlank;

public record UserPasswordReq(@NotBlank String password) {}


