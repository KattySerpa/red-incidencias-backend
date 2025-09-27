package com.operadora.incidentes.web.dto.admin;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;

public record UserResp(Long id, String nombre, String email, RolUsuario rol, boolean activo) {
    public static UserResp from(Usuario u) {
        return new UserResp(u.getId(), u.getNombreCompleto(), u.getUsername().toLowerCase(), u.getRol(), u.isActivo());
    }
}


