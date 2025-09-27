package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.security.JwtService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public record LoginReq(@NotBlank String email, @NotBlank String password) {}
    public record ChangePasswordReq(@NotBlank String email, @NotBlank String oldPassword, @NotBlank String newPassword) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginReq req) {
        // Buscar usuario por username (que contiene el email) case-insensitive
        Usuario u = usuarioRepository.findByUsernameIgnoreCase(req.email())
                .orElse(null);
        
        // Si no existe → 401 (no filtrar existencia)
        if (u == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }
        
        // Comparar contraseña con BCrypt primero
        if (!passwordEncoder.matches(req.password(), u.getHashPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "INVALID_CREDENTIALS"));
        }
        
        // Si activo=false, verificar flujo de primer login
        if (!u.isActivo()) {
            // Si password es "1234" y rol es JEFE o TECNICO → mustChangePassword
            if ("1234".equals(req.password()) && 
                (u.getRol() == RolUsuario.JEFE || u.getRol() == RolUsuario.TECNICO)) {
                return ResponseEntity.ok(Map.of(
                    "mustChangePassword", true,
                    "email", resolveEmail(u)
                ));
            } else {
                return ResponseEntity.status(401).body(Map.of("error", "USER_INACTIVE"));
            }
        }
        
        // Mapear rol de DB a Spring Security con normalización JEFE_OPERACIONES -> JEFE
        String roleName = u.getRol().name().equals("JEFE_OPERACIONES") ? "JEFE" : u.getRol().name();
        String role = "ROLE_" + roleName.toUpperCase();
        
        // Generar JWT con subject = email (lowercase) y claim roles
        String email = resolveEmail(u);
        String token = jwtService.generateToken(email, new String[]{ role });
        long expiresIn = 1800L; // 30 min
        
        // Responder JSON
        return ResponseEntity.ok(Map.of(
                "access_token", token,
                "expires_in", expiresIn,
                "email", email,
                "roles", new String[]{ role }
        ));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordReq req) {
        // Buscar usuario por email
        Usuario u = usuarioRepository.findByUsernameIgnoreCase(req.email())
                .orElse(null);
        
        if (u == null) {
            return ResponseEntity.status(401).body(Map.of("error", "USER_NOT_FOUND"));
        }
        
        // Validar que oldPassword sea "1234"
        if (!passwordEncoder.matches(req.oldPassword(), u.getHashPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "INVALID_CREDENTIALS"));
        }
        
        // Rechazar si newPassword es "1234"
        if ("1234".equals(req.newPassword())) {
            return ResponseEntity.status(400).body(Map.of("error", "PASSWORD_NOT_ALLOWED"));
        }
        
        // Validar longitud mínima
        if (req.newPassword().length() < 8) {
            return ResponseEntity.status(400).body(Map.of("error", "WEAK_PASSWORD"));
        }
        
        // Actualizar password y activar usuario
        u.setHashPassword(passwordEncoder.encode(req.newPassword()));
        u.setActivo(true);
        usuarioRepository.save(u);
        
        return ResponseEntity.noContent().build();
    }

    private String resolveEmail(Usuario u) {
        // Usuario tiene el email mapeado como 'username'
        if (u.getUsername() == null || u.getUsername().isBlank()) {
            throw new IllegalStateException("Usuario sin email");
        }
        return u.getUsername().toLowerCase();
    }
}


