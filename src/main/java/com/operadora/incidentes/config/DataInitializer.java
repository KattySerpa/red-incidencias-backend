package com.operadora.incidentes.config;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.domain.model.Zona;
import com.operadora.incidentes.domain.repo.ZonaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ZonaRepository zonaRepository;

    @Bean
    CommandLineRunner seedUsers() {
        return args -> {
            createIfNotExists("admin", "Administrador", RolUsuario.ADMIN, "admin123");
            createIfNotExists("jefe1", "Jefe Operaciones", RolUsuario.JEFE, "jefe123");
            createIfNotExists("jefe", "Jefe Operaciones", RolUsuario.JEFE, "jefe123");
            createIfNotExists("tec1", "Tecnico Uno", RolUsuario.TECNICO, "tec123");
            createIfNotExists("visor1", "Usuario Visor", RolUsuario.VISOR, "visor123");
            createIfNotExists("katty", "Usuario Katty", RolUsuario.TECNICO, "katty123");

            // Zonas de ejemplo
            if (zonaRepository.count() == 0) {
                zonaRepository.save(Zona.builder().departamento("Lima").provincia("Lima").distrito("Miraflores").build());
                zonaRepository.save(Zona.builder().departamento("Lima").provincia("Lima").distrito("San Isidro").build());
                zonaRepository.save(Zona.builder().departamento("Cusco").provincia(null).distrito(null).build());
                log.info("Zonas sembradas");
            }

            // Asociar zonas al jefe1 y jefe
            usuarioRepository.findByUsername("jefe1").ifPresent(jefe -> {
                var zonas = new java.util.HashSet<Zona>(zonaRepository.findAll());
                jefe.setZonas(zonas);
                usuarioRepository.save(jefe);
                log.info("Zonas asociadas a jefe1: {} zonas", zonas.size());
            });
            usuarioRepository.findByUsername("jefe").ifPresent(jefe -> {
                var zonas = new java.util.HashSet<Zona>(zonaRepository.findAll());
                jefe.setZonas(zonas);
                usuarioRepository.save(jefe);
                log.info("Zonas asociadas a jefe: {} zonas", zonas.size());
            });
        };
    }

    private void createIfNotExists(String username, String nombre, RolUsuario rol, String rawPassword) {
        usuarioRepository.findByUsername(username).ifPresentOrElse(u -> {}, () -> {
            Usuario u = new Usuario();
            u.setUsername(username);
            u.setNombreCompleto(nombre);
            u.setRol(rol);
            u.setActivo(true);
            u.setHashPassword(passwordEncoder.encode(rawPassword));
            usuarioRepository.save(u);
            log.info("Usuario sembrado: {} ({})", username, rol);
        });
    }
}
