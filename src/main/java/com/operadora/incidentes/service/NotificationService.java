package com.operadora.incidentes.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void enviarCreacionIncidencia(String codigo, String site) {
        // Stub: aquí iría el envío real vía correo
        log.info("[MAIL-STUB] Nueva incidencia creada: {} en site {}", codigo, site);
    }

    public void enviarAsignacionIncidencia(String codigo, String tecnicoUsername) {
        // Stub: aquí iría el envío real vía correo
        log.info("[MAIL-STUB] Incidencia {} asignada a técnico {}", codigo, tecnicoUsername);
    }
}
