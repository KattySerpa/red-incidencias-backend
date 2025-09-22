package com.operadora.incidentes.domain.model;

import com.operadora.incidentes.domain.model.enums.RolUsuario;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.Set;
import com.operadora.incidentes.domain.model.converters.UserRoleConverter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "usuarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mapear 'username' de la app al campo 'email' de la BD (CITEXT UNIQUE)
    // Indicamos citext explícito y tipo JDBC OTHER para que pase la validación de esquema
    @Column(name = "email", nullable = false, unique = true, columnDefinition = "citext")
    @JdbcTypeCode(SqlTypes.OTHER)
    private String username;

    // Mapear 'nombreCompleto' al campo 'nombre'
    @Column(name = "nombre", nullable = false)
    private String nombreCompleto;

    @Convert(converter = UserRoleConverter.class)
    @Column(name = "rol", nullable = false, columnDefinition = "user_role")
    @JdbcTypeCode(SqlTypes.OTHER)
    private RolUsuario rol;

    @Column(name = "hash_password", nullable = false)
    private String hashPassword;

    @Column(nullable = false)
    @Builder.Default
    private boolean activo = true;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private OffsetDateTime creadoEn = OffsetDateTime.now();

    // Zonas que gestiona (aplicable para JEFE_OPERACIONES). EAGER para exponer en /usuarios/me fácilmente.
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_zonas",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "zona_id")
    )
    private Set<Zona> zonas;
}
