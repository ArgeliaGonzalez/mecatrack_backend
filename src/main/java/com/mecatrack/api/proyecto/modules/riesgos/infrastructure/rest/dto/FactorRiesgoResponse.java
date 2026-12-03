package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto;

public record FactorRiesgoResponse(
        String factor,
        long alumnosAfectados
) {}