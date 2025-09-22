package com.operadora.incidentes.domain.model.enums;

public enum EstadoIncidencia {
    ABIERTO("Abierto"),
    EN_PROGRESO("En Progreso"),
    RESUELTO("Resuelto"),
    CERRADO("Cerrado");

    private final String displayName;

    EstadoIncidencia(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
