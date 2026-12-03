package com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto;

public record DistribucionUnidadResponse(
        Integer numeroUnidad,
        String nombreTema,
        long aprobados,
        long regulares,
        long reprobados
) {}
