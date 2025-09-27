package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Bitacora;
import com.operadora.incidentes.domain.repo.BitacoraRepository;
import com.operadora.incidentes.web.dto.BitacoraResp;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/bitacora")
@RequiredArgsConstructor
public class BitacoraController {

    private final BitacoraRepository bitacoraRepository;

    @GetMapping("/incidencia/{incidenciaId}")
    public List<BitacoraResp> porIncidencia(@PathVariable Long incidenciaId) {
        return bitacoraRepository.findByIncidenciaIdOrderByFechaDesc(incidenciaId)
                .stream().map(BitacoraResp::from).toList();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<BitacoraResp> porUsuarioYRango(
            @PathVariable Long usuarioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta) {
        return bitacoraRepository.findByUsuarioIdAndFechaBetweenOrderByFechaDesc(usuarioId, desde, hasta)
                .stream().map(BitacoraResp::from).toList();
    }
}
