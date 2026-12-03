package com.mecatrack.api.proyecto.modules.perfil.infrastructure.persistence;

import com.mecatrack.api.proyecto.modules.perfil.domain.model.MateriaCarga;
import com.mecatrack.api.proyecto.modules.perfil.domain.model.PerfilDocente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PerfilRepository {

    @PersistenceContext
    private EntityManager em;

    public Optional<PerfilDocente> findPerfilById(Integer idUsuario) {
        @SuppressWarnings("unchecked")
        List<Object[]> usuarioRows = em.createNativeQuery("""
                SELECT IdUsuario, NombreCompleto, CorreoAcademico, Departamento, Rol, CuentaVerificada
                FROM Usuarios
                WHERE IdUsuario = :idUsuario
                """)
                .setParameter("idUsuario", idUsuario)
                .getResultList();

        if (usuarioRows.isEmpty()) {
            return Optional.empty();
        }

        Object[] u = usuarioRows.get(0);

        @SuppressWarnings("unchecked")
        List<Object> periodoRows = em.createNativeQuery("""
                SELECT TOP 1 NombrePeriodo
                FROM PeriodosLectivos
                WHERE Activo = 1
                ORDER BY IdPeriodo DESC
                """).getResultList();
        String periodoActivo = periodoRows.isEmpty() ? "Sin periodo activo" : periodoRows.get(0).toString();

        @SuppressWarnings("unchecked")
        List<Object[]> materiasRows = em.createNativeQuery("""
                SELECT mg.IdMateriaGrupo, mg.NombreMateria, mg.GrupoSemestre, COUNT(im.IdInscripcion) AS TotalAlumnos
                FROM MateriasGrupos mg
                JOIN PeriodosLectivos p ON p.IdPeriodo = mg.IdPeriodo
                LEFT JOIN InscripcionesMateria im ON im.IdMateriaGrupo = mg.IdMateriaGrupo
                WHERE mg.IdUsuario = :idUsuario AND p.Activo = 1
                GROUP BY mg.IdMateriaGrupo, mg.NombreMateria, mg.GrupoSemestre
                ORDER BY mg.IdMateriaGrupo ASC
                """)
                .setParameter("idUsuario", idUsuario)
                .getResultList();

        List<MateriaCarga> carga = materiasRows.stream()
                .map(r -> new MateriaCarga(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        (String) r[2],
                        ((Number) r[3]).longValue()
                ))
                .toList();

        long totalAlumnos = carga.stream().mapToLong(MateriaCarga::getTotalAlumnos).sum();

        Number alertasCount = (Number) em.createNativeQuery("""
                SELECT COUNT(DISTINCT im.IdInscripcion)
                FROM InscripcionesMateria im
                JOIN MateriasGrupos mg ON mg.IdMateriaGrupo = im.IdMateriaGrupo
                JOIN PeriodosLectivos p ON p.IdPeriodo = mg.IdPeriodo
                WHERE mg.IdUsuario = :idUsuario
                  AND p.Activo = 1
                  AND im.NivelRiesgo IN ('Medio', 'Alto')
                """)
                .setParameter("idUsuario", idUsuario)
                .getSingleResult();

        return Optional.of(new PerfilDocente(
                ((Number) u[0]).intValue(),
                (String) u[1],
                (String) u[2],
                (String) u[3],
                (String) u[4],
                Boolean.TRUE.equals(u[5]),
                periodoActivo,
                carga.size(),
                totalAlumnos,
                alertasCount.longValue(),
                carga
        ));
    }

    public boolean existsCorreoEnOtroUsuario(String correo, Integer idUsuarioActual) {
        Number count = (Number) em.createNativeQuery("""
                SELECT COUNT(1)
                FROM Usuarios
                WHERE CorreoAcademico = :correo AND IdUsuario <> :idUsuario
                """)
                .setParameter("correo", correo)
                .setParameter("idUsuario", idUsuarioActual)
                .getSingleResult();
        return count.intValue() > 0;
    }

    public void updateDatosBasicos(Integer idUsuario, String nombreCompleto, String correoAcademico, String departamento) {
        em.createNativeQuery("""
                UPDATE Usuarios
                SET NombreCompleto = :nombre,
                    CorreoAcademico = :correo,
                    Departamento = :depto
                WHERE IdUsuario = :idUsuario
                """)
                .setParameter("nombre", nombreCompleto)
                .setParameter("correo", correoAcademico)
                .setParameter("depto", departamento)
                .setParameter("idUsuario", idUsuario)
                .executeUpdate();
    }
}