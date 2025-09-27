package com.operadora.incidentes.web.dto.usuario;

import com.operadora.incidentes.domain.model.Usuario;

public record UsuarioMeResp(Long id, String nombre, String email, String rol, boolean activo) {
    public static UsuarioMeResp from(Usuario u) {
        return new UsuarioMeResp(
                u.getId(),
                u.getNombreCompleto(),
                u.getUsername().toLowerCase(),
                u.getRol().name(),
                u.isActivo()
        );
    }
}
