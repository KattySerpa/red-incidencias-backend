package com.operadora.incidentes.service;

import com.operadora.incidentes.domain.model.Evidencia;
import com.operadora.incidentes.domain.model.Bitacora;
import com.operadora.incidentes.domain.repo.EvidenciaRepository;
import com.operadora.incidentes.domain.repo.IncidenciaRepository;
import com.operadora.incidentes.domain.repo.UsuarioRepository;
import com.operadora.incidentes.domain.repo.BitacoraRepository;
import com.operadora.incidentes.web.error.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EvidenceService {

    private final IncidenciaRepository incidenciaRepository;
    private final EvidenciaRepository evidenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final BitacoraRepository bitacoraRepository;

    @Value("${storage.evidence-dir:uploads}")
    private String storageDir;

    @Transactional
    public Evidencia subirEvidencia(Long incidenciaId, Long usuarioId, MultipartFile file, String comentario) {
        var incidencia = incidenciaRepository.findById(incidenciaId)
                .orElseThrow(() -> new NotFoundException("Incidencia no encontrada"));
        var usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

        try {
            Path base = Paths.get(storageDir).toAbsolutePath();
            Files.createDirectories(base);
            String safeName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path target = base.resolve(safeName);
            Files.copy(file.getInputStream(), target);

            var ev = Evidencia.builder()
                    .incidencia(incidencia)
                    .urlArchivo(target.toString())
                    .nombreArchivo(file.getOriginalFilename())
                    .contentType(file.getContentType())
                    .sizeBytes(file.getSize())
                    .subidoPor(usuario)
                    .comentario(comentario)
                    .build();
            ev = evidenciaRepository.save(ev);
            log.info("Evidencia guardada en {} ({} bytes)", target, file.getSize());

            // Registrar bitácora
            var bit = Bitacora.builder()
                    .incidencia(incidencia)
                    .usuario(usuario)
                    .accion("ADJUNTAR")
                    .detalle("Archivo: " + file.getOriginalFilename())
                    .build();
            bitacoraRepository.save(bit);
            return ev;
        } catch (IOException e) {
            throw new RuntimeException("Error guardando archivo", e);
        }
    }
}
