package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto;

import java.math.BigDecimal;

public record TrayectoriaSemestreResponse(
        Integer numeroSemestre,
        BigDecimal promedioSemestre
) {}
