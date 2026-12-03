package com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto;

public record AccionPrioritariaResponse(
        Integer idAccion,
        String titulo,
        String descripcion,
        String severidad,
        boolean resuelta
) {}