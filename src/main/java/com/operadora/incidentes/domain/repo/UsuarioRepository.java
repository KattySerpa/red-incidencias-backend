package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByUsernameIgnoreCase(String username);
    List<Usuario> findByRol(RolUsuario rol);
    List<Usuario> findByActivoTrue();
    List<Usuario> findByRolAndActivoTrue(RolUsuario rol);
}
