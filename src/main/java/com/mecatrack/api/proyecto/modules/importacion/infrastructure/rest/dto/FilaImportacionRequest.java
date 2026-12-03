package com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record FilaImportacionRequest(
        @NotBlank String matricula,
        @NotBlank String nombreCompleto,
        BigDecimal unidad1,
        BigDecimal unidad2,
        BigDecimal unidad3,
        BigDecimal unidad4,
        BigDecimal unidad5,
        BigDecimal unidad6,
        BigDecimal asistenciaPorcentaje
) {}
