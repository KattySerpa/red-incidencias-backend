package com.operadora.incidentes.web.controller;

import com.operadora.incidentes.domain.model.Antena;
import com.operadora.incidentes.domain.repo.AntenaRepository;
import com.operadora.incidentes.web.dto.AntenaResp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/antenas")
@RequiredArgsConstructor
@Slf4j
public class AntenaController {

    private final AntenaRepository repo;

    @GetMapping
    public List<AntenaResp> listar() {
        log.info("list antena");
        return repo.findAll().stream()
                .map(a -> new AntenaResp(a.getId(), a.getCodigo(), a.getNombre()))
                .collect(Collectors.toList());
    }
}
