package com.operadora.incidentes.domain.model;

import com.operadora.incidentes.domain.model.enums.TipoEvidencia;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "evidencias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evidencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "incidencia_id")
    private Incidencia incidencia;

    @Column(nullable = false)
    private String urlArchivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TipoEvidencia tipo = TipoEvidencia.IMAGEN;

    private String nombreArchivo;
    private String contentType;
    private Long sizeBytes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subido_por")
    private Usuario subidoPor;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private OffsetDateTime subidoEn = OffsetDateTime.now();

    private String comentario;
}
