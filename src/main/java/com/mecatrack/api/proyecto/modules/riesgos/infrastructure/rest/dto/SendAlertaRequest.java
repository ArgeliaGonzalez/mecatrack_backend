package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SendAlertaRequest(
        @NotNull Integer idInscripcion,
        Integer idUsuarioEmisor,
        Integer semanaEvaluacion,
        @NotBlank String nivelRiesgo,
        @NotBlank String factorPrincipal,
        String recomendacion
) {}