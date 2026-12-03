package com.mecatrack.api.proyecto.modules.panel.infrastructure.persistence;

import com.mecatrack.api.proyecto.modules.panel.domain.model.AccionPrioritaria;
import com.mecatrack.api.proyecto.modules.panel.domain.model.DistribucionUnidad;
import com.mecatrack.api.proyecto.modules.panel.domain.model.PanelRendimiento;
import com.mecatrack.api.proyecto.modules.panel.domain.model.UnidadReprobacion;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class PanelRepository {

    @PersistenceContext
    private EntityManager em;

    public Optional<PanelRendimiento> findResumenByGrupo(Integer idMateriaGrupo) {
        @SuppressWarnings("unchecked")
        List<Object[]> cabRows = em.createNativeQuery("""
                SELECT mg.IdMateriaGrupo, mg.NombreMateria, mg.GrupoSemestre, p.NombrePeriodo
                FROM MateriasGrupos mg
                JOIN PeriodosLectivos p ON p.IdPeriodo = mg.IdPeriodo
                WHERE mg.IdMateriaGrupo = :idGrupo
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        if (cabRows.isEmpty()) {
            return Optional.empty();
        }

        Object[] cab = cabRows.get(0);

        @SuppressWarnings("unchecked")
        List<Object[]> inscRows = em.createNativeQuery("""
                SELECT PromedioParcial, NivelRiesgo, UnidadesReprobadas
                FROM InscripcionesMateria
                WHERE IdMateriaGrupo = :idGrupo
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        long totalAlumnos = inscRows.size();
        BigDecimal sumaPromedios = BigDecimal.ZERO;
        long alumnosEnRiesgo = 0;
        long regularesDestacados = 0;
        long enRegla = 0;
        long reprobadosCount = 0;

        for (Object[] row : inscRows) {
            BigDecimal prom = row[0] != null ? (BigDecimal) row[0] : BigDecimal.ZERO;
            String riesgo = row[1] != null ? row[1].toString() : "Bajo";
            int rep = row[2] != null ? ((Number) row[2]).intValue() : 0;

            sumaPromedios = sumaPromedios.add(prom);

            if ("Alto".equalsIgnoreCase(riesgo) || "Medio".equalsIgnoreCase(riesgo)) {
                alumnosEnRiesgo++;
            }
            if (prom.compareTo(BigDecimal.valueOf(75)) >= 0) {
                regularesDestacados++;
            }
            if (rep > 0 || prom.compareTo(BigDecimal.valueOf(70)) < 0) {
                reprobadosCount++;
            } else {
                enRegla++;
            }
        }

        BigDecimal promedioGeneral = totalAlumnos == 0
                ? BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
                : sumaPromedios.divide(BigDecimal.valueOf(totalAlumnos), 1, RoundingMode.HALF_UP);

        BigDecimal pctEnRegla = porcentaje(enRegla, totalAlumnos);
        BigDecimal pctEnRiesgo = porcentaje(alumnosEnRiesgo, totalAlumnos);
        BigDecimal pctReprobados = porcentaje(reprobadosCount, totalAlumnos);

        @SuppressWarnings("unchecked")
        List<Object[]> unidadesRaw = em.createNativeQuery("""
                SELECT u.NumeroUnidad,
                       u.NombreTema,
                       SUM(CASE WHEN cu.Calificacion >= 85 THEN 1 ELSE 0 END) AS Aprobados,
                       SUM(CASE WHEN cu.Calificacion >= u.CalificacionMinimaAprobatoria AND cu.Calificacion < 85 THEN 1 ELSE 0 END) AS Regulares,
                       SUM(CASE WHEN cu.Calificacion < u.CalificacionMinimaAprobatoria THEN 1 ELSE 0 END) AS Reprobados
                FROM UnidadesMateria u
                LEFT JOIN CalificacionesUnidad cu ON cu.IdUnidad = u.IdUnidad
                WHERE u.IdMateriaGrupo = :idGrupo
                GROUP BY u.NumeroUnidad, u.NombreTema
                ORDER BY u.NumeroUnidad ASC
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        List<DistribucionUnidad> distribucion = new ArrayList<>();
        List<UnidadReprobacion> reprobaciones = new ArrayList<>();

        for (Object[] uRow : unidadesRaw) {
            int numUnidad = ((Number) uRow[0]).intValue();
            String tema = (String) uRow[1];
            long ap = uRow[2] != null ? ((Number) uRow[2]).longValue() : 0L;
            long reg = uRow[3] != null ? ((Number) uRow[3]).longValue() : 0L;
            long rep = uRow[4] != null ? ((Number) uRow[4]).longValue() : 0L;

            distribucion.add(new DistribucionUnidad(numUnidad, tema, ap, reg, rep));
            reprobaciones.add(new UnidadReprobacion(numUnidad, tema, rep, porcentaje(rep, totalAlumnos)));
        }

        reprobaciones.sort((a, b) -> b.getPorcentajeReprobacion().compareTo(a.getPorcentajeReprobacion()));

        @SuppressWarnings("unchecked")
        List<Object[]> accionesRaw = em.createNativeQuery("""
                SELECT IdAccion, Titulo, Descripcion, Severidad, Resuelta
                FROM AccionesPrioritarias
                WHERE IdMateriaGrupo = :idGrupo AND Resuelta = 0
                ORDER BY IdAccion DESC
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        List<AccionPrioritaria> acciones = accionesRaw.stream()
                .map(r -> new AccionPrioritaria(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        (String) r[2],
                        (String) r[3],
                        Boolean.TRUE.equals(r[4])
                ))
                .toList();

        return Optional.of(new PanelRendimiento(
                ((Number) cab[0]).intValue(),
                (String) cab[1],
                (String) cab[2],
                (String) cab[3],
                totalAlumnos,
                promedioGeneral,
                alumnosEnRiesgo,
                regularesDestacados,
                pctEnRegla,
                pctEnRiesgo,
                pctReprobados,
                distribucion,
                reprobaciones,
                acciones
        ));
    }

    private BigDecimal porcentaje(long parte, long total) {
        if (total <= 0) {
            return BigDecimal.ZERO.setScale(0, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(parte * 100.0 / total).setScale(0, RoundingMode.HALF_UP);
    }
}