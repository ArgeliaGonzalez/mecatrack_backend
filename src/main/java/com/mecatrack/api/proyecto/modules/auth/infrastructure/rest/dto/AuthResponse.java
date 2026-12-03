package com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto;

public record AuthResponse(
        Integer idUsuario,
        String nombreCompleto,
        String correoAcademico,
        String departamento,
        String rol,
        String mensaje
) {}