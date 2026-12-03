package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AddAlumnoManualRequest(
        @NotBlank String matricula,
        @NotBlank String nombreCompleto,
        @NotNull Integer idMateriaGrupo,
        BigDecimal unidad1,
        BigDecimal unidad2,
        BigDecimal unidad3,
        BigDecimal unidad4,
        BigDecimal unidad5,
        BigDecimal unidad6,
        BigDecimal asistenciaPorcentaje
) {}
