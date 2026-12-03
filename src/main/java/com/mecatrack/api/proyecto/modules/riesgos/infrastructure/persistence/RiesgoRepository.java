package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.persistence;

import com.mecatrack.api.proyecto.modules.riesgos.domain.model.AlumnoAtencion;
import com.mecatrack.api.proyecto.modules.riesgos.domain.model.EvolucionAlertaSemana;
import com.mecatrack.api.proyecto.modules.riesgos.domain.model.FactorRiesgoItem;
import com.mecatrack.api.proyecto.modules.riesgos.domain.model.IndicadoresRiesgo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RiesgoRepository {

    @PersistenceContext
    private EntityManager em;

    public IndicadoresRiesgo findIndicadoresByGrupo(Integer idMateriaGrupo, String filtroNivel) {
        @SuppressWarnings("unchecked")
        List<Object[]> inscRows = em.createNativeQuery("""
                SELECT im.IdInscripcion, a.IdAlumno, a.Matricula, a.NombreCompleto, mg.GrupoSemestre,
                       im.NivelRiesgo, im.PromedioParcial, im.AsistenciaPorcentaje, im.UnidadesReprobadas,
                       im.TendenciaDescendente, im.TotalAsistencias, im.TotalAusencias
                FROM InscripcionesMateria im
                JOIN Alumnos a ON a.IdAlumno = im.IdAlumno
                JOIN MateriasGrupos mg ON mg.IdMateriaGrupo = im.IdMateriaGrupo
                WHERE im.IdMateriaGrupo = :idGrupo
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        long riesgoAltoCount = 0;
        long riesgoMedioCount = 0;
        long asistenciaCriticaCount = 0;
        long unidadesReprobadasTotal = 0;

        long factorCalifBaja = 0;
        long factorAsistCritica = 0;
        long factorUnidadesRep = 0;
        long factorTendenciaDesc = 0;

        List<AlumnoAtencion> candidatos = new ArrayList<>();

        for (Object[] r : inscRows) {
            int idIns = ((Number) r[0]).intValue();
            int idAlu = ((Number) r[1]).intValue();
            String mat = (String) r[2];
            String nom = (String) r[3];
            String grp = (String) r[4];
            String riesgo = r[5] != null ? r[5].toString() : "Bajo";
            BigDecimal prom = r[6] != null ? (BigDecimal) r[6] : BigDecimal.ZERO;
            BigDecimal asist = r[7] != null ? (BigDecimal) r[7] : BigDecimal.ZERO;
            int rep = r[8] != null ? ((Number) r[8]).intValue() : 0;
            boolean tendencia = Boolean.TRUE.equals(r[9]);
            int totalAsist = r[10] != null ? ((Number) r[10]).intValue() : 0;
            int totalAus = r[11] != null ? ((Number) r[11]).intValue() : 0;
            boolean asistenciaDesconocida = totalAsist == 0 && totalAus == 0; // acta sin asistencia

            if ("Alto".equalsIgnoreCase(riesgo)) {
                riesgoAltoCount++;
            } else if ("Medio".equalsIgnoreCase(riesgo)) {
                riesgoMedioCount++;
            }

            if (!asistenciaDesconocida && asist.compareTo(BigDecimal.valueOf(80)) < 0) {
                asistenciaCriticaCount++;
                factorAsistCritica++;
            }
            if (prom.compareTo(BigDecimal.valueOf(70)) < 0) {
                factorCalifBaja++;
            }
            if (rep > 0) {
                unidadesReprobadasTotal += rep;
                factorUnidadesRep++;
            }
            if (tendencia) {
                factorTendenciaDesc++;
            }

            if ("Alto".equalsIgnoreCase(riesgo) || "Medio".equalsIgnoreCase(riesgo)) {
                boolean incluir = filtroNivel == null
                        || filtroNivel.isBlank()
                        || "Todos".equalsIgnoreCase(filtroNivel)
                        || filtroNivel.equalsIgnoreCase(riesgo);

                if (incluir) {
                    candidatos.add(new AlumnoAtencion(
                            idIns, idAlu, mat, nom, grp, riesgo, prom, asist, rep
                    ));
                }
            }
        }

        List<FactorRiesgoItem> factores = List.of(
                new FactorRiesgoItem("Calificación baja", factorCalifBaja),
                new FactorRiesgoItem("Asistencia crítica", factorAsistCritica),
                new FactorRiesgoItem("Unidades reprobadas", factorUnidadesRep),
                new FactorRiesgoItem("Tendencia descendente", factorTendenciaDesc)
        );

        // Evolución semanal (Semanas 1 a 4) desde AlertasRiesgo
        @SuppressWarnings("unchecked")
        List<Object[]> alertRows = em.createNativeQuery("""
                SELECT ar.SemanaEvaluacion, ar.NivelRiesgo, COUNT(1)
                FROM AlertasRiesgo ar
                JOIN InscripcionesMateria im ON im.IdInscripcion = ar.IdInscripcion
                WHERE im.IdMateriaGrupo = :idGrupo AND ar.SemanaEvaluacion IN (1, 2, 3, 4)
                GROUP BY ar.SemanaEvaluacion, ar.NivelRiesgo
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        Map<Integer, long[]> mapaSemanas = new HashMap<>();
        for (int s = 1; s <= 4; s++) {
            mapaSemanas.put(s, new long[]{0L, 0L}); // [alto, medio]
        }

        for (Object[] ar : alertRows) {
            if (ar[0] == null || ar[1] == null) continue;
            int sem = ((Number) ar[0]).intValue();
            String niv = ar[1].toString();
            long cnt = ((Number) ar[2]).longValue();
            long[] pair = mapaSemanas.get(sem);
            if (pair != null) {
                if ("Alto".equalsIgnoreCase(niv)) {
                    pair[0] += cnt;
                } else if ("Medio".equalsIgnoreCase(niv)) {
                    pair[1] += cnt;
                }
            }
        }

        List<EvolucionAlertaSemana> evolucion = new ArrayList<>();
        for (int s = 1; s <= 4; s++) {
            long[] pair = mapaSemanas.get(s);
            evolucion.add(new EvolucionAlertaSemana(s, "Sem " + s, pair[0], pair[1]));
        }

        return new IndicadoresRiesgo(
                idMateriaGrupo,
                riesgoAltoCount,
                riesgoMedioCount,
                asistenciaCriticaCount,
                unidadesReprobadasTotal,
                factores,
                evolucion,
                candidatos
        );
    }

    public void insertAlerta(
            Integer idInscripcion,
            Integer idUsuarioEmisor,
            Integer semanaEvaluacion,
            String nivelRiesgo,
            String factorPrincipal,
            String recomendacion
    ) {
        em.createNativeQuery("""
                INSERT INTO AlertasRiesgo
                (IdInscripcion, IdUsuarioEmisor, SemanaEvaluacion, NivelRiesgo, FactorPrincipal, Recomendacion, AlertaEnviada)
                VALUES (:idIns, :idUsu, :sem, :niv, :fac, :rec, 1)
                """)
                .setParameter("idIns", idInscripcion)
                .setParameter("idUsu", idUsuarioEmisor)
                .setParameter("sem", semanaEvaluacion)
                .setParameter("niv", nivelRiesgo)
                .setParameter("fac", factorPrincipal)
                .setParameter("rec", recomendacion)
                .executeUpdate();
    }

    public void insertReporte(Integer idUsuario, Integer idMateriaGrupo, Integer idAlumno, String tipoReporte) {
        em.createNativeQuery("""
                INSERT INTO ReportesGenerados (IdUsuario, IdMateriaGrupo, IdAlumno, TipoReporte)
                VALUES (:idUsu, :idGrupo, :idAlu, :tipo)
                """)
                .setParameter("idUsu", idUsuario)
                .setParameter("idGrupo", idMateriaGrupo)
                .setParameter("idAlu", idAlumno)
                .setParameter("tipo", tipoReporte)
                .executeUpdate();
    }
}
