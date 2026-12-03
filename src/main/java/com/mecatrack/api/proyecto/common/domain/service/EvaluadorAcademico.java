package com.mecatrack.api.proyecto.common.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class EvaluadorAcademico {

    private EvaluadorAcademico() {}

    public static BigDecimal calcularPromedio(List<BigDecimal> calificaciones) {
        if (calificaciones == null || calificaciones.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal suma = calificaciones.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return suma.divide(BigDecimal.valueOf(calificaciones.size()), 2, RoundingMode.HALF_UP);
    }

    public static int contarUnidadesReprobadas(List<BigDecimal> calificaciones, BigDecimal minimaAprobatoria) {
        if (calificaciones == null || calificaciones.isEmpty()) return 0;
        return (int) calificaciones.stream()
                .filter(c -> c.compareTo(minimaAprobatoria) < 0)
                .count();
    }

    public static String determinarNivelRiesgo(
            BigDecimal promedio,
            BigDecimal asistenciaPorcentaje,
            int unidadesReprobadas
    ) {
        if (unidadesReprobadas >= 2
                || promedio.compareTo(BigDecimal.valueOf(70)) < 0
                || asistenciaPorcentaje.compareTo(BigDecimal.valueOf(75)) < 0) {
            return "Alto";
        }
        if (unidadesReprobadas == 1
                || asistenciaPorcentaje.compareTo(BigDecimal.valueOf(80)) < 0
                || promedio.compareTo(BigDecimal.valueOf(80)) < 0) {
            return "Medio";
        }
        return "Bajo";
    }
}
