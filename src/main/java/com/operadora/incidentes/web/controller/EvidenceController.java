package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Evidencia;
import com.operadora.incidentes.domain.repo.EvidenciaRepository;
import com.operadora.incidentes.service.EvidenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/incidencias/{incidenciaId}/evidencias")
@RequiredArgsConstructor
public class EvidenceController {

    private final EvidenceService evidenceService;
    private final EvidenciaRepository evidenciaRepository;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Evidencia subir(@PathVariable Long incidenciaId,
                           @RequestParam Long usuarioId,
                           @RequestPart("file") MultipartFile file,
                           @RequestParam(required = false) String comentario) {
        return evidenceService.subirEvidencia(incidenciaId, usuarioId, file, comentario);
    }

    @GetMapping
    public List<Evidencia> listar(@PathVariable Long incidenciaId) {
        return evidenciaRepository.findByIncidenciaId(incidenciaId);
    }
}
