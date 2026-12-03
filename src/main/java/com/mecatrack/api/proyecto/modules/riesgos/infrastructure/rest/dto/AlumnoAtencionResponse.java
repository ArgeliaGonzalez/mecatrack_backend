package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto;

import java.math.BigDecimal;

public record AlumnoAtencionResponse(
        Integer idInscripcion,
        Integer idAlumno,
        String matricula,
        String nombreCompleto,
        String grupoSemestre,
        String nivelRiesgo,
        BigDecimal promedio,
        BigDecimal unidad1,
        BigDecimal unidad2,
        BigDecimal unidad3,
        BigDecimal unidad4,
        BigDecimal unidad5,
        BigDecimal unidad6,
        BigDecimal asistenciaPorcentaje,
        int unidadesReprobadas
) {}