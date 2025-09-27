package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.web.dto.admin.UserResp;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping
    public List<Usuario> listar(@RequestParam(required = false) RolUsuario rol,
                                @RequestParam(required = false, defaultValue = "true") Boolean soloActivos) {
        if (rol != null) {
            return usuarioRepository.findByRol(rol);
        }
        return Boolean.TRUE.equals(soloActivos) ? usuarioRepository.findByActivoTrue() : usuarioRepository.findAll();
    }

    @GetMapping("/me")
    public UserResp me(Authentication authentication) {
        var username = authentication.getName();
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(username).orElseThrow();
        return UserResp.from(usuario);
    }
}
