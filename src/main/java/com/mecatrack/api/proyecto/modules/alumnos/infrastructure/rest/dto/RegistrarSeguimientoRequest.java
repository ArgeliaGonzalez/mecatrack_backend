package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarSeguimientoRequest(
        @NotNull Integer idUsuarioDocente,
        @NotBlank String tipoSeguimiento,
        @NotBlank String notas
) {}
