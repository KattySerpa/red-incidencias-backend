package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Antena;
import com.operadora.incidentes.domain.repo.AntenaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/antenas")
@RequiredArgsConstructor
public class AntenaController {

    private final AntenaRepository repo;

    @GetMapping
    public List<Antena> listar() {
        return repo.findAll();
    }
}
