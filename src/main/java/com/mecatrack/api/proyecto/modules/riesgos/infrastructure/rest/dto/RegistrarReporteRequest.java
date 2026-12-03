package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrarReporteRequest(
        @NotNull Integer idUsuario,
        Integer idMateriaGrupo,
        Integer idAlumno,
        @NotBlank String tipoReporte
) {}