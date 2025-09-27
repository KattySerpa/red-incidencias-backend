package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.web.dto.perfil.PerfilResp;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class PerfilController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public PerfilResp obtenerPerfil(Authentication auth) {
        Usuario usuario = usuarioRepository.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        return new PerfilResp(
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getUsername().toLowerCase(),
                usuario.getRol().name(),
                usuario.isActivo()
        );
    }
}
