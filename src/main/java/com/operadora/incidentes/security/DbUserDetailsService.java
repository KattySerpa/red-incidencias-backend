package com.operadora.incidentes.security;

import com.operadora.incidentes.domain.model.Usuario;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Buscar por username (que contiene el email) case-insensitive
        Usuario u = usuarioRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
        if (!u.isActivo()) {
            throw new DisabledException("Usuario inactivo: " + username);
        }
        // Mapear rol con normalización JEFE_OPERACIONES -> JEFE para compatibilidad
        String roleName = u.getRol().name().equals("JEFE_OPERACIONES") ? "JEFE" : u.getRol().name();
        Collection<? extends GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + roleName));
        return new User(resolveEmail(u), u.getHashPassword(), authorities);
    }

    private String resolveEmail(Usuario u) {
        // Usuario tiene el email mapeado como 'username'
        if (u.getUsername() == null || u.getUsername().isBlank()) {
            throw new IllegalStateException("Usuario sin email");
        }
        return u.getUsername().toLowerCase();
    }
}
