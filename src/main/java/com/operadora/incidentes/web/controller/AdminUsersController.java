package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.web.dto.admin.UserCreateReq;
import com.operadora.incidentes.web.dto.admin.UserPasswordReq;
import com.operadora.incidentes.web.dto.admin.UserResp;
import com.operadora.incidentes.web.dto.admin.UserUpdateReq;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUsersController {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> crear(@Valid @RequestBody UserCreateReq req) {
        if (repo.findByUsernameIgnoreCase(req.email()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email ya existe");
        }
        
        // Validaciones de password según estado activo
        if (Boolean.TRUE.equals(req.activo())) {
            // Usuario activo: no puede usar "1234" y debe ser fuerte
            if ("1234".equals(req.password())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "PASSWORD_NOT_ALLOWED"));
            }
            if (req.password() == null || req.password().length() < 8) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "WEAK_PASSWORD"));
            }
        } else {
            // Usuario inactivo: debe usar exactamente "1234"
            if (!"1234".equals(req.password())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "DEFAULT_PASSWORD_REQUIRED"));
            }
        }
        Usuario u = Usuario.builder()
                .nombreCompleto(req.nombre())
                .username(req.email())
                .rol(req.rol())
                .activo(Boolean.TRUE.equals(req.activo()))
                .hashPassword(encoder.encode(req.password()))
                .build();
        try {
            u = repo.save(u);
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Email duplicado");
        }
        return ResponseEntity.created(URI.create("/api/admin/users/" + u.getId())).body(UserResp.from(u));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResp> actualizar(@PathVariable Long id, @Valid @RequestBody UserUpdateReq req) {
        Usuario u = repo.findById(id).orElseThrow();
        u.setNombreCompleto(req.nombre());
        u.setRol(req.rol());
        u.setActivo(Boolean.TRUE.equals(req.activo()));
        u = repo.save(u);
        return ResponseEntity.ok(UserResp.from(u));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResp> listar(@RequestParam(required = false) RolUsuario rol,
                                 @RequestParam(required = false) Boolean activo) {
        List<Usuario> base;
        if (rol != null) {
            base = repo.findByRol(rol);
        } else if (activo != null) {
            base = activo ? repo.findByActivoTrue() : repo.findAll();
        } else {
            base = repo.findAll();
        }
        return base.stream().map(UserResp::from).toList();
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cambiarPassword(@PathVariable Long id, @Valid @RequestBody UserPasswordReq req) {
        Usuario u = repo.findById(id).orElseThrow();
        u.setHashPassword(encoder.encode(req.password()));
        repo.save(u);
        return ResponseEntity.noContent().build();
    }
}


