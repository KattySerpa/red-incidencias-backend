package com.operadora.incidentes.web.dto;

import com.operadora.incidentes.domain.model.Bitacora;
import org.hibernate.Hibernate;

import java.time.OffsetDateTime;

public record BitacoraResp(
        Long id,
        String accion,
        String detalle,
        OffsetDateTime fecha,
        UsuarioMini usuario
) {
    public record UsuarioMini(Long id, String username, String nombreCompleto) {}
    public static BitacoraResp from(Bitacora b) {
        Long uid = null;
        String uname = null;
        String nombre = null;
        if (b.getUsuario() != null) {
            // getId() no inicializa el proxy; para username/nombre, solo si está inicializado
            uid = b.getUsuario().getId();
            if (Hibernate.isInitialized(b.getUsuario())) {
                uname = b.getUsuario().getUsername();
                nombre = b.getUsuario().getNombreCompleto();
            }
        }
        return new BitacoraResp(
                b.getId(),
                b.getAccion(),
                b.getDetalle(),
                b.getFecha(),
                new UsuarioMini(uid, uname, nombre)
        );
    }
}
