package com.operadora.incidentes.domain.repo;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.model.enums.RolUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    @Query(value = "select * from usuarios where email = cast(:email as citext) limit 1", nativeQuery = true)
    Optional<Usuario> findByEmail(@Param("email") String email);
    List<Usuario> findByRol(RolUsuario rol);
    List<Usuario> findByActivoTrue();
}
