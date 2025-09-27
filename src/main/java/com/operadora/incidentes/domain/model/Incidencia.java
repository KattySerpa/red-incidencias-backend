package com.operadora.incidentes.domain.model;

import com.operadora.incidentes.domain.model.enums.EstadoIncidencia;
import com.operadora.incidentes.domain.model.enums.TipoFalla;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "incidencias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo; // INC-YYYYMM-00001

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30, name = "tipo_falla")
    private TipoFalla tipoFalla;

    @Column(length = 2000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoIncidencia estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por", nullable = false)
    private Usuario creadoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private Usuario tecnicoAsignado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "antena_id", nullable = false)
    private Antena antena;

    private OffsetDateTime horaInicio;
    private OffsetDateTime horaCierre;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private OffsetDateTime creadoEn = OffsetDateTime.now();

    @Column(nullable = false, name = "actualizado_en")
    private OffsetDateTime actualizadoEn;

    @PrePersist
    public void onCreate() {
        if (this.creadoEn == null) {
            this.creadoEn = OffsetDateTime.now();
        }
        if (this.actualizadoEn == null) {
            this.actualizadoEn = OffsetDateTime.now();
        }
    }

    @PreUpdate
    public void onUpdate() {
        this.actualizadoEn = OffsetDateTime.now();
    }
}
