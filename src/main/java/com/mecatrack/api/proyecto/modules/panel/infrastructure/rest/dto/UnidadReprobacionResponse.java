package com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto;

import java.math.BigDecimal;

public record UnidadReprobacionResponse(
        Integer numeroUnidad,
        String nombreTema,
        long alumnosReprobados,
        BigDecimal porcentajeReprobacion
) {}
