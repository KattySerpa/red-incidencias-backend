package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Zona;
import com.operadora.incidentes.domain.repo.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/zonas")
@RequiredArgsConstructor
public class ZonaController {

    private final ZonaRepository zonaRepository;

    @GetMapping
    public List<Zona> listar() {
        return zonaRepository.findAll();
    }
}
