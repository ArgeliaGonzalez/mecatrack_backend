package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public record AlumnoFichaResponse(
        Integer idInscripcion,
        Integer idAlumno,
        String matricula,
        String nombreCompleto,
        String carrera,
        String grupoSemestre,
        String periodoNombre,
        String nivelRiesgo,
        BigDecimal promedioGeneral,
        BigDecimal unidad1,
        BigDecimal unidad2,
        BigDecimal unidad3,
        BigDecimal unidad4,
        BigDecimal unidad5,
        BigDecimal unidad6,
        BigDecimal asistenciaPorcentaje,
        int totalAsistencias,
        int totalAusencias,
        String recomendacionIntervencion,
        List<TrayectoriaSemestreResponse> trayectoria
) {}