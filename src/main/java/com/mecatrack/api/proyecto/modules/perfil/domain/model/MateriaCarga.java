package com.mecatrack.api.proyecto.modules.perfil.domain.model;

public class MateriaCarga {
    private Integer idMateriaGrupo;
    private String nombreMateria;
    private String grupoSemestre;
    private long totalAlumnos;

    public MateriaCarga(Integer idMateriaGrupo, String nombreMateria, String grupoSemestre, long totalAlumnos) {
        this.idMateriaGrupo = idMateriaGrupo;
        this.nombreMateria = nombreMateria;
        this.grupoSemestre = grupoSemestre;
        this.totalAlumnos = totalAlumnos;
    }

    public Integer getIdMateriaGrupo() { return idMateriaGrupo; }
    public String getNombreMateria() { return nombreMateria; }
    public String getGrupoSemestre() { return grupoSemestre; }
    public long getTotalAlumnos() { return totalAlumnos; }
}