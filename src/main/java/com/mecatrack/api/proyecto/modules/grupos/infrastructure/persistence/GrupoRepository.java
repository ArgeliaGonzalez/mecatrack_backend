package com.mecatrack.api.proyecto.modules.grupos.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;

@Repository
public class GrupoRepository {

    public record GrupoRef(Integer idMateriaGrupo, String nombreMateria, String grupoSemestre, boolean creado) {}

    @PersistenceContext
    private EntityManager em;

    public GrupoRef findOrCreate(Integer idUsuario, String carrera, String nombreMateria,
                                 String grupoSemestre, int numeroUnidades) {
        Number existeUsuario = (Number) em.createNativeQuery("SELECT COUNT(1) FROM Usuarios WHERE IdUsuario = :id")
                .setParameter("id", idUsuario).getSingleResult();
        if (existeUsuario.intValue() == 0) {
            throw new IllegalArgumentException("El docente indicado no existe.");
        }

        String materia = limpiar(nombreMateria);
        String grupo = limpiar(grupoSemestre);
        int idPeriodo = getOrCreatePeriodoActivo();

        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery("""
                SELECT IdMateriaGrupo, NombreMateria, GrupoSemestre
                FROM MateriasGrupos
                WHERE IdUsuario = :idUsuario AND IdPeriodo = :idPeriodo
                """)
                .setParameter("idUsuario", idUsuario)
                .setParameter("idPeriodo", idPeriodo)
                .getResultList();

        for (Object[] r : rows) {
            if (norm((String) r[1]).equals(norm(materia)) && norm((String) r[2]).equals(norm(grupo))) {
                int id = ((Number) r[0]).intValue();
                ensureUnidades(id, numeroUnidades);
                return new GrupoRef(id, (String) r[1], (String) r[2], false);
            }
        }

        em.createNativeQuery("""
                INSERT INTO MateriasGrupos (IdUsuario, IdPeriodo, Carrera, NombreMateria, GrupoSemestre)
                VALUES (:idUsuario, :idPeriodo, :carrera, :materia, :grupo)
                """)
                .setParameter("idUsuario", idUsuario)
                .setParameter("idPeriodo", idPeriodo)
                .setParameter("carrera", carrera == null || carrera.isBlank() ? "Ingeniería en Mecatrónica" : limpiar(carrera))
                .setParameter("materia", materia)
                .setParameter("grupo", grupo)
                .executeUpdate();

        int idNuevo = ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)")
                .getSingleResult()).intValue();
        ensureUnidades(idNuevo, numeroUnidades);
        return new GrupoRef(idNuevo, materia, grupo, true);
    }
    public void ensureUnidades(Integer idMateriaGrupo, int numeroUnidades) {
        int n = Math.max(1, Math.min(6, numeroUnidades));
        Number actuales = (Number) em.createNativeQuery(
                        "SELECT COALESCE(MAX(NumeroUnidad), 0) FROM UnidadesMateria WHERE IdMateriaGrupo = :id")
                .setParameter("id", idMateriaGrupo).getSingleResult();
        for (int i = actuales.intValue() + 1; i <= n; i++) {
            em.createNativeQuery("""
                    INSERT INTO UnidadesMateria (IdMateriaGrupo, NumeroUnidad, NombreTema)
                    VALUES (:id, :num, :tema)
                    """)
                    .setParameter("id", idMateriaGrupo)
                    .setParameter("num", i)
                    .setParameter("tema", "Unidad " + i)
                    .executeUpdate();
        }
    }

    public boolean perteneceADocente(Integer idMateriaGrupo, Integer idUsuario) {
        Number n = (Number) em.createNativeQuery(
                        "SELECT COUNT(1) FROM MateriasGrupos WHERE IdMateriaGrupo = :g AND IdUsuario = :u")
                .setParameter("g", idMateriaGrupo).setParameter("u", idUsuario).getSingleResult();
        return n.intValue() > 0;
    }

    private int getOrCreatePeriodoActivo() {
        @SuppressWarnings("unchecked")
        List<Object> activos = em.createNativeQuery(
                "SELECT TOP 1 IdPeriodo FROM PeriodosLectivos WHERE Activo = 1 ORDER BY IdPeriodo DESC").getResultList();
        if (!activos.isEmpty()) {
            return ((Number) activos.get(0)).intValue();
        }

        LocalDate hoy = LocalDate.now();
        int mes = hoy.getMonthValue();
        String nombre = mes <= 5 ? "Enero - Mayo " + hoy.getYear()
                : mes <= 8 ? "Junio - Agosto " + hoy.getYear()
                : "Septiembre - Diciembre " + hoy.getYear();

        @SuppressWarnings("unchecked")
        List<Object> porNombre = em.createNativeQuery(
                        "SELECT TOP 1 IdPeriodo FROM PeriodosLectivos WHERE NombrePeriodo = :n")
                .setParameter("n", nombre).getResultList();
        if (!porNombre.isEmpty()) {
            int id = ((Number) porNombre.get(0)).intValue();
            em.createNativeQuery("UPDATE PeriodosLectivos SET Activo = 1 WHERE IdPeriodo = :id")
                    .setParameter("id", id).executeUpdate();
            return id;
        }

        em.createNativeQuery("INSERT INTO PeriodosLectivos (NombrePeriodo, Activo) VALUES (:n, 1)")
                .setParameter("n", nombre).executeUpdate();
        return ((Number) em.createNativeQuery("SELECT CAST(@@IDENTITY AS INT)").getSingleResult()).intValue();
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }

    private static String norm(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "");
    }
}
