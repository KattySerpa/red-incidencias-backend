package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.web.dto.admin.UserResp;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogos")
@RequiredArgsConstructor
public class CatalogosController {

    private final UsuarioRepository usuarioRepository;

    @GetMapping("/tecnicos")
    @PreAuthorize("hasRole('JEFE')")
    public List<UserResp> listarTecnicos() {
        List<Usuario> tecnicos = usuarioRepository.findByRolAndActivoTrue(RolUsuario.TECNICO);
        return tecnicos.stream()
                .map(UserResp::from)
                .toList();
    }

    @GetMapping("/jefes")
    @PreAuthorize("hasRole('JEFE') or hasRole('TECNICO')")
    public List<UserResp> listarJefes() {
        List<Usuario> jefes = usuarioRepository.findByRolAndActivoTrue(RolUsuario.JEFE);
        return jefes.stream()
                .map(UserResp::from)
                .toList();
    }
}
