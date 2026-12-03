package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.persistence;

import com.mecatrack.api.proyecto.modules.alumnos.domain.model.AlumnoFicha;
import com.mecatrack.api.proyecto.modules.alumnos.domain.model.AlumnoResumen;
import com.mecatrack.api.proyecto.modules.alumnos.domain.model.TrayectoriaSemestre;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class AlumnoRepository {

    @PersistenceContext
    private EntityManager em;

    public List<AlumnoResumen> findByGrupoFiltros(Integer idMateriaGrupo, String riesgo, String q) {
        StringBuilder sql = new StringBuilder("""
                SELECT im.IdInscripcion, a.IdAlumno, a.Matricula, a.NombreCompleto, mg.GrupoSemestre,
                       im.AsistenciaPorcentaje, im.PromedioParcial, im.UnidadesReprobadas, im.NivelRiesgo
                FROM InscripcionesMateria im
                JOIN Alumnos a ON a.IdAlumno = im.IdAlumno
                JOIN MateriasGrupos mg ON mg.IdMateriaGrupo = im.IdMateriaGrupo
                WHERE im.IdMateriaGrupo = :idGrupo
                """);

        if (riesgo != null && !riesgo.isBlank() && !"Todos".equalsIgnoreCase(riesgo)) {
            if ("En riesgo".equalsIgnoreCase(riesgo) || "Van mal".equalsIgnoreCase(riesgo)) {
                sql.append(" AND im.NivelRiesgo IN ('Alto', 'Medio') ");
            } else if ("Aprobados".equalsIgnoreCase(riesgo) || "Van bien".equalsIgnoreCase(riesgo)) {
                sql.append(" AND im.NivelRiesgo = 'Bajo' ");
            } else {
                sql.append(" AND im.NivelRiesgo = :riesgo ");
            }
        }

        if (q != null && !q.isBlank()) {
            sql.append(" AND (LOWER(a.NombreCompleto) LIKE LOWER(:q) OR LOWER(a.Matricula) LIKE LOWER(:q)) ");
        }

        sql.append(" ORDER BY a.NombreCompleto ASC ");

        var query = em.createNativeQuery(sql.toString()).setParameter("idGrupo", idMateriaGrupo);

        if (riesgo != null && !riesgo.isBlank()
                && !"Todos".equalsIgnoreCase(riesgo)
                && !"En riesgo".equalsIgnoreCase(riesgo)
                && !"Van mal".equalsIgnoreCase(riesgo)
                && !"Aprobados".equalsIgnoreCase(riesgo)
                && !"Van bien".equalsIgnoreCase(riesgo)) {
            query.setParameter("riesgo", riesgo);
        }

        if (q != null && !q.isBlank()) {
            query.setParameter("q", "%" + q.trim() + "%");
        }

        @SuppressWarnings("unchecked")
        List<Object[]> rows = query.getResultList();

        return rows.stream().map(r -> {
            Integer idInscripcion = ((Number) r[0]).intValue();
            BigDecimal[] u = getUnidadesMapa(idInscripcion);
            return new AlumnoResumen(
                    idInscripcion,
                    ((Number) r[1]).intValue(),
                    (String) r[2],
                    (String) r[3],
                    (String) r[4],
                    r[5] != null ? (BigDecimal) r[5] : BigDecimal.ZERO,
                    r[6] != null ? (BigDecimal) r[6] : BigDecimal.ZERO,
                    u[0], u[1], u[2], u[3], u[4], u[5],
                    r[7] != null ? ((Number) r[7]).intValue() : 0,
                    r[8] != null ? r[8].toString() : "Bajo"
            );
        }).toList();
    }

    public AlumnoResumen insertManual(
            String matricula,
            String nombreCompleto,
            Integer idMateriaGrupo,
            List<BigDecimal> unidades,
            BigDecimal asistenciaPorcentaje,
            BigDecimal promedio,
            int reprobadas,
            String nivelRiesgo
    ) {
        @SuppressWarnings("unchecked")
        List<Object> existing = em.createNativeQuery("SELECT IdAlumno FROM Alumnos WHERE Matricula = :mat")
                .setParameter("mat", matricula)
                .getResultList();

        Integer idAlumno;
        if (existing.isEmpty()) {
            em.createNativeQuery("""
                    INSERT INTO Alumnos (Matricula, NombreCompleto)
                    VALUES (:mat, :nombre)
                    """)
                    .setParameter("mat", matricula)
                    .setParameter("nombre", nombreCompleto)
                    .executeUpdate();

            idAlumno = ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)")
                    .getSingleResult()).intValue();
        } else {
            idAlumno = ((Number) existing.get(0)).intValue();
        }

        BigDecimal asistPctSafe = asistenciaPorcentaje != null ? asistenciaPorcentaje : BigDecimal.ZERO;
        boolean asistConocida = asistenciaPorcentaje != null;
        int asistencias = !asistConocida ? 0 : asistPctSafe.multiply(BigDecimal.valueOf(32))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP).intValue();
        int ausencias = !asistConocida ? 0 : Math.max(0, 32 - asistencias);

        em.createNativeQuery("""
                INSERT INTO InscripcionesMateria
                (IdAlumno, IdMateriaGrupo, TotalAsistencias, TotalAusencias, AsistenciaPorcentaje,
                 PromedioParcial, UnidadesReprobadas, NivelRiesgo)
                VALUES (:idAlumno, :idGrupo, :asist, :aus, :asistPct, :prom, :rep, :riesgo)
                """)
                .setParameter("idAlumno", idAlumno)
                .setParameter("idGrupo", idMateriaGrupo)
                .setParameter("asist", asistencias)
                .setParameter("aus", ausencias)
                .setParameter("asistPct", asistPctSafe)
                .setParameter("prom", promedio)
                .setParameter("rep", reprobadas)
                .setParameter("riesgo", nivelRiesgo)
                .executeUpdate();

        Integer idInscripcion = ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)")
                .getSingleResult()).intValue();

        upsertUnidades(idMateriaGrupo, idInscripcion, unidades);

        String grupo = (String) em.createNativeQuery("SELECT GrupoSemestre FROM MateriasGrupos WHERE IdMateriaGrupo = :idGrupo")
                .setParameter("idGrupo", idMateriaGrupo)
                .getSingleResult();

        BigDecimal[] u = getUnidadesMapa(idInscripcion);

        return new AlumnoResumen(
                idInscripcion, idAlumno, matricula, nombreCompleto, grupo,
                asistPctSafe, promedio,
                u[0], u[1], u[2], u[3], u[4], u[5],
                reprobadas, nivelRiesgo
        );
    }

    public Optional<AlumnoResumen> updateCalificaciones(
            Integer idInscripcion,
            List<BigDecimal> unidades,
            BigDecimal asistenciaPorcentaje,
            BigDecimal promedio,
            int reprobadas,
            String nivelRiesgo
    ) {
        @SuppressWarnings("unchecked")
        List<Object> grupoRows = em.createNativeQuery(
                        "SELECT IdMateriaGrupo FROM InscripcionesMateria WHERE IdInscripcion = :idIns")
                .setParameter("idIns", idInscripcion)
                .getResultList();

        if (grupoRows.isEmpty()) {
            return Optional.empty();
        }

        Integer idMateriaGrupo = ((Number) grupoRows.get(0)).intValue();
        BigDecimal asistPctSafe = asistenciaPorcentaje != null ? asistenciaPorcentaje : BigDecimal.ZERO;
        // Asistencia desconocida (null): se guarda 0 / 0 para poder distinguirla de una asistencia real.
        boolean asistConocida = asistenciaPorcentaje != null;
        int asistencias = !asistConocida ? 0 : asistPctSafe.multiply(BigDecimal.valueOf(32))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP).intValue();
        int ausencias = !asistConocida ? 0 : Math.max(0, 32 - asistencias);

        em.createNativeQuery("""
                UPDATE InscripcionesMateria
                SET TotalAsistencias = :asist,
                    TotalAusencias = :aus,
                    AsistenciaPorcentaje = :asistPct,
                    PromedioParcial = :prom,
                    UnidadesReprobadas = :rep,
                    NivelRiesgo = :riesgo,
                    UltimaActualizacion = SYSDATETIME()
                WHERE IdInscripcion = :idIns
                """)
                .setParameter("asist", asistencias)
                .setParameter("aus", ausencias)
                .setParameter("asistPct", asistPctSafe)
                .setParameter("prom", promedio)
                .setParameter("rep", reprobadas)
                .setParameter("riesgo", nivelRiesgo)
                .setParameter("idIns", idInscripcion)
                .executeUpdate();

        upsertUnidades(idMateriaGrupo, idInscripcion, unidades);

        @SuppressWarnings("unchecked")
        List<Object[]> resRows = em.createNativeQuery("""
                SELECT im.IdInscripcion, a.IdAlumno, a.Matricula, a.NombreCompleto, mg.GrupoSemestre,
                       im.AsistenciaPorcentaje, im.PromedioParcial, im.UnidadesReprobadas, im.NivelRiesgo
                FROM InscripcionesMateria im
                JOIN Alumnos a ON a.IdAlumno = im.IdAlumno
                JOIN MateriasGrupos mg ON mg.IdMateriaGrupo = im.IdMateriaGrupo
                WHERE im.IdInscripcion = :idIns
                """)
                .setParameter("idIns", idInscripcion)
                .getResultList();

        if (resRows.isEmpty()) {
            return Optional.empty();
        }

        Object[] r = resRows.get(0);
        BigDecimal[] u = getUnidadesMapa(idInscripcion);

        return Optional.of(new AlumnoResumen(
                ((Number) r[0]).intValue(),
                ((Number) r[1]).intValue(),
                (String) r[2],
                (String) r[3],
                (String) r[4],
                r[5] != null ? (BigDecimal) r[5] : BigDecimal.ZERO,
                r[6] != null ? (BigDecimal) r[6] : BigDecimal.ZERO,
                u[0], u[1], u[2], u[3], u[4], u[5],
                r[7] != null ? ((Number) r[7]).intValue() : 0,
                r[8] != null ? r[8].toString() : "Bajo"
        ));
    }

    private void upsertUnidades(Integer idMateriaGrupo, Integer idInscripcion, List<BigDecimal> unidades) {
        if (unidades == null || unidades.isEmpty()) {
            return;
        }

        @SuppressWarnings("unchecked")
        List<Object> idsRaw = em.createNativeQuery(
                        "SELECT IdUnidad FROM UnidadesMateria WHERE IdMateriaGrupo = :idGrupo ORDER BY NumeroUnidad ASC")
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        List<Integer> idsUnidades = idsRaw.stream().map(x -> ((Number) x).intValue()).toList();

        for (int i = 0; i < unidades.size() && i < idsUnidades.size(); i++) {
            BigDecimal cal = unidades.get(i);
            if (cal == null) {
                continue;
            }
            Integer idUnidad = idsUnidades.get(i);
            int aprobada = cal.compareTo(BigDecimal.valueOf(70)) >= 0 ? 1 : 0;

            int updated = em.createNativeQuery("""
                    UPDATE CalificacionesUnidad
                    SET Calificacion = :cal, Aprobada = :aprob, FechaActualizacion = SYSDATETIME()
                    WHERE IdInscripcion = :idIns AND IdUnidad = :idUnid
                    """)
                    .setParameter("cal", cal)
                    .setParameter("aprob", aprobada)
                    .setParameter("idIns", idInscripcion)
                    .setParameter("idUnid", idUnidad)
                    .executeUpdate();

            if (updated == 0) {
                em.createNativeQuery("""
                        INSERT INTO CalificacionesUnidad (IdInscripcion, IdUnidad, Calificacion, Aprobada)
                        VALUES (:idIns, :idUnid, :cal, :aprob)
                        """)
                        .setParameter("idIns", idInscripcion)
                        .setParameter("idUnid", idUnidad)
                        .setParameter("cal", cal)
                        .setParameter("aprob", aprobada)
                        .executeUpdate();
            }
        }
    }

    private BigDecimal[] getUnidadesMapa(Integer idInscripcion) {
        BigDecimal[] result = new BigDecimal[6];
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery("""
                SELECT um.NumeroUnidad, cu.Calificacion
                FROM CalificacionesUnidad cu
                JOIN UnidadesMateria um ON um.IdUnidad = cu.IdUnidad
                WHERE cu.IdInscripcion = :idIns
                """)
                .setParameter("idIns", idInscripcion)
                .getResultList();

        Map<Integer, BigDecimal> porNumero = new HashMap<>();
        for (Object[] row : rows) {
            if (row[0] != null && row[1] != null) {
                porNumero.put(((Number) row[0]).intValue(), (BigDecimal) row[1]);
            }
        }
        for (int i = 0; i < 6; i++) {
            result[i] = porNumero.get(i + 1);
        }
        return result;
    }

    public Optional<AlumnoFicha> findFichaByInscripcion(Integer idInscripcion) {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery("""
                SELECT im.IdInscripcion, a.IdAlumno, a.Matricula, a.NombreCompleto, a.Carrera,
                       mg.GrupoSemestre, p.NombrePeriodo, im.NivelRiesgo, im.PromedioParcial,
                       im.AsistenciaPorcentaje, im.TotalAsistencias, im.TotalAusencias
                FROM InscripcionesMateria im
                JOIN Alumnos a ON a.IdAlumno = im.IdAlumno
                JOIN MateriasGrupos mg ON mg.IdMateriaGrupo = im.IdMateriaGrupo
                JOIN PeriodosLectivos p ON p.IdPeriodo = mg.IdPeriodo
                WHERE im.IdInscripcion = :idIns
                """)
                .setParameter("idIns", idInscripcion)
                .getResultList();

        if (rows.isEmpty()) {
            return Optional.empty();
        }

        Object[] r = rows.get(0);
        Integer idIns = ((Number) r[0]).intValue();
        Integer idAlumno = ((Number) r[1]).intValue();
        String nivelRiesgo = r[7] != null ? r[7].toString() : "Bajo";
        BigDecimal[] u = getUnidadesMapa(idIns);

        @SuppressWarnings("unchecked")
        List<Object[]> trayRows = em.createNativeQuery("""
                SELECT NumeroSemestre, PromedioSemestre
                FROM TrayectoriaSemestralAlumno
                WHERE IdAlumno = :idAlumno
                ORDER BY NumeroSemestre ASC
                """)
                .setParameter("idAlumno", idAlumno)
                .getResultList();

        List<TrayectoriaSemestre> trayectoria = new ArrayList<>();
        for (Object[] tr : trayRows) {
            trayectoria.add(new TrayectoriaSemestre(
                    ((Number) tr[0]).intValue(),
                    tr[1] != null ? (BigDecimal) tr[1] : BigDecimal.ZERO
            ));
        }

        String recomendacion = "Bajo".equalsIgnoreCase(nivelRiesgo)
                ? "El alumno mantiene un desempeño favorable. Continuar monitoreo ordinario."
                : "Atención: se sugiere seguimiento cercano y canalización a Tutoría académica.";

        return Optional.of(new AlumnoFicha(
                idIns,
                idAlumno,
                (String) r[2],
                (String) r[3],
                (String) r[4],
                (String) r[5],
                (String) r[6],
                nivelRiesgo,
                r[8] != null ? (BigDecimal) r[8] : BigDecimal.ZERO,
                u[0], u[1], u[2], u[3], u[4], u[5],
                r[9] != null ? (BigDecimal) r[9] : BigDecimal.ZERO,
                r[10] != null ? ((Number) r[10]).intValue() : 0,
                r[11] != null ? ((Number) r[11]).intValue() : 0,
                recomendacion,
                trayectoria
        ));
    }

    public void insertSeguimiento(Integer idInscripcion, Integer idUsuarioDocente, String tipoSeguimiento, String notas) {
        em.createNativeQuery("""
                INSERT INTO SeguimientosAlumno (IdInscripcion, IdUsuarioDocente, TipoSeguimiento, Notas)
                VALUES (:idIns, :idDoc, :tipo, :notas)
                """)
                .setParameter("idIns", idInscripcion)
                .setParameter("idDoc", idUsuarioDocente)
                .setParameter("tipo", tipoSeguimiento)
                .setParameter("notas", notas)
                .executeUpdate();
    }
}