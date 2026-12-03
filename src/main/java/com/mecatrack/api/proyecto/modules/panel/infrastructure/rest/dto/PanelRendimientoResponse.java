package com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record PanelRendimientoResponse(
        Integer idMateriaGrupo,
        String nombreMateria,
        String grupoSemestre,
        String nombrePeriodo,
        long totalAlumnos,
        BigDecimal promedioGeneral,
        long alumnosEnRiesgo,
        long regularesDestacados,
        BigDecimal porcentajeEnRegla,
        BigDecimal porcentajeEnRiesgo,
        BigDecimal porcentajeReprobados,
        List<DistribucionUnidadResponse> distribucionPorUnidad,
        List<UnidadReprobacionResponse> unidadesMayorReprobacion,
        List<AccionPrioritariaResponse> accionesPrioritarias
) {}
