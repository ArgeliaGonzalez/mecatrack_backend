package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto;

import java.math.BigDecimal;

public record AlumnoResumenResponse(
        Integer idInscripcion,
        Integer idAlumno,
        String matricula,
        String nombreCompleto,
        String grupoSemestre,
        BigDecimal asistenciaPorcentaje,
        BigDecimal promedioParcial,
        BigDecimal unidad1,
        BigDecimal unidad2,
        BigDecimal unidad3,
        BigDecimal unidad4,
        BigDecimal unidad5,
        BigDecimal unidad6,
        int unidadesReprobadas,
        String nivelRiesgo
) {}