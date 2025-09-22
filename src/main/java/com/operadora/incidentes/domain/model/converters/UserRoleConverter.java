package com.operadora.incidentes.domain.model.converters;

import com.operadora.incidentes.domain.model.enums.RolUsuario;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class UserRoleConverter implements AttributeConverter<RolUsuario, String> {
    @Override
    public String convertToDatabaseColumn(RolUsuario attribute) {
        if (attribute == null) return null;
        return switch (attribute) {
            case ADMIN -> "admin";
            case JEFE_OPERACIONES -> "jefe";
            case TECNICO -> "tecnico";
            case VISOR -> "visor";
        };
    }

    @Override
    public RolUsuario convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return switch (dbData) {
            case "admin" -> RolUsuario.ADMIN;
            case "jefe" -> RolUsuario.JEFE_OPERACIONES;
            case "tecnico" -> RolUsuario.TECNICO;
            case "visor" -> RolUsuario.VISOR;
            default -> throw new IllegalArgumentException("Rol desconocido: " + dbData);
        };
    }
}
