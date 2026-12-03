package com.mecatrack.api.proyecto.modules.importacion.infrastructure.persistence;

import com.mecatrack.api.proyecto.modules.importacion.domain.model.FilaImportacionAlumno;
import com.mecatrack.api.proyecto.modules.importacion.domain.model.ImportacionRegistro;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Repository
public class ImportacionRepository {

    @PersistenceContext
    private EntityManager em;

    public ImportacionRegistro saveBitacora(
            Integer idUsuario,
            Integer idMateriaGrupo,
            String nombreArchivo,
            String formatoArchivo,
            String estadoImportacion,
            int registrosProcesados
    ) {
        em.createNativeQuery("""
                INSERT INTO ImportacionesDatos
                (IdUsuario, IdMateriaGrupo, NombreArchivo, FormatoArchivo, EstadoImportacion, RegistrosProcesados)
                VALUES (:idUsu, :idGrupo, :nombre, :formato, :estado, :regs)
                """)
                .setParameter("idUsu", idUsuario)
                .setParameter("idGrupo", idMateriaGrupo)
                .setParameter("nombre", nombreArchivo)
                .setParameter("formato", formatoArchivo)
                .setParameter("estado", estadoImportacion)
                .setParameter("regs", registrosProcesados)
                .executeUpdate();

        Integer idImp = ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)")
                .getSingleResult()).intValue();

        return new ImportacionRegistro(
                idImp, idUsuario, idMateriaGrupo, nombreArchivo,
                formatoArchivo, estadoImportacion, registrosProcesados, LocalDateTime.now()
        );
    }

    public void upsertAlumnoCalificaciones(
            Integer idMateriaGrupo,
            FilaImportacionAlumno fila,
            BigDecimal promedio,
            int reprobadas,
            String nivelRiesgo
    ) {
        @SuppressWarnings("unchecked")
        List<Object> alumnoRows = em.createNativeQuery(
                        "SELECT IdAlumno FROM Alumnos WHERE Matricula = :mat")
                .setParameter("mat", fila.getMatricula())
                .getResultList();

        Integer idAlumno;
        if (alumnoRows.isEmpty()) {
            em.createNativeQuery("""
                    INSERT INTO Alumnos (Matricula, NombreCompleto)
                    VALUES (:mat, :nombre)
                    """)
                    .setParameter("mat", fila.getMatricula())
                    .setParameter("nombre", fila.getNombreCompleto())
                    .executeUpdate();

            idAlumno = ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)")
                    .getSingleResult()).intValue();
        } else {
            idAlumno = ((Number) alumnoRows.get(0)).intValue();
            em.createNativeQuery("""
                    UPDATE Alumnos SET NombreCompleto = :nombre WHERE IdAlumno = :idAlumno
                    """)
                    .setParameter("nombre", fila.getNombreCompleto())
                    .setParameter("idAlumno", idAlumno)
                    .executeUpdate();
        }

        BigDecimal asistPctSafe = fila.getAsistenciaPorcentaje() != null
                ? fila.getAsistenciaPorcentaje()
                : BigDecimal.ZERO;

        boolean asistConocida = fila.getAsistenciaPorcentaje() != null;
        int asistencias = !asistConocida ? 0 : asistPctSafe
                .multiply(BigDecimal.valueOf(32))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                .intValue();
        int ausencias = !asistConocida ? 0 : Math.max(0, 32 - asistencias);

        @SuppressWarnings("unchecked")
        List<Object> inscRows = em.createNativeQuery("""
                SELECT IdInscripcion FROM InscripcionesMateria
                WHERE IdAlumno = :idAlumno AND IdMateriaGrupo = :idGrupo
                """)
                .setParameter("idAlumno", idAlumno)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        Integer idInscripcion;
        if (inscRows.isEmpty()) {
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

            idInscripcion = ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)")
                    .getSingleResult()).intValue();
        } else {
            idInscripcion = ((Number) inscRows.get(0)).intValue();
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
        }

        List<BigDecimal> calificaciones = Arrays.asList(
                fila.getUnidad1(),
                fila.getUnidad2(),
                fila.getUnidad3(),
                fila.getUnidad4(),
                fila.getUnidad5(),
                fila.getUnidad6()
        );

        @SuppressWarnings("unchecked")
        List<Object> unidadesRaw = em.createNativeQuery(
                        "SELECT IdUnidad FROM UnidadesMateria WHERE IdMateriaGrupo = :idGrupo ORDER BY NumeroUnidad ASC")
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        List<Integer> idsUnidades = unidadesRaw.stream().map(x -> ((Number) x).intValue()).toList();

        for (int i = 0; i < calificaciones.size() && i < idsUnidades.size(); i++) {
            BigDecimal cal = calificaciones.get(i);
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

    public List<ImportacionRegistro> findByGrupo(Integer idMateriaGrupo) {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery("""
                SELECT IdImportacion, IdUsuario, IdMateriaGrupo, NombreArchivo,
                       FormatoArchivo, EstadoImportacion, RegistrosProcesados, FechaImportacion
                FROM ImportacionesDatos
                WHERE IdMateriaGrupo = :idGrupo
                ORDER BY FechaImportacion DESC
                """)
                .setParameter("idGrupo", idMateriaGrupo)
                .getResultList();

        return rows.stream().map(r -> {
            LocalDateTime fecha = null;
            if (r[7] instanceof Timestamp ts) {
                fecha = ts.toLocalDateTime();
            } else if (r[7] instanceof LocalDateTime ldt) {
                fecha = ldt;
            }
            return new ImportacionRegistro(
                    ((Number) r[0]).intValue(),
                    ((Number) r[1]).intValue(),
                    ((Number) r[2]).intValue(),
                    (String) r[3],
                    (String) r[4],
                    (String) r[5],
                    r[6] != null ? ((Number) r[6]).intValue() : 0,
                    fecha
            );
        }).toList();
    }
}