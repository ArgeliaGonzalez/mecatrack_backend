package com.mecatrack.api.proyecto.modules.riesgos.domain.model;

import java.math.BigDecimal;

public class AlumnoAtencion {
    private Integer idInscripcion;
    private Integer idAlumno;
    private String matricula;
    private String nombreCompleto;
    private String grupoSemestre;
    private String nivelRiesgo;
    private BigDecimal promedio;
    private BigDecimal asistenciaPorcentaje;
    private int unidadesReprobadas;

    public AlumnoAtencion(
            Integer idInscripcion,
            Integer idAlumno,
            String matricula,
            String nombreCompleto,
            String grupoSemestre,
            String nivelRiesgo,
            BigDecimal promedio,
            BigDecimal asistenciaPorcentaje,
            int unidadesReprobadas
    ) {
        this.idInscripcion = idInscripcion;
        this.idAlumno = idAlumno;
        this.matricula = matricula;
        this.nombreCompleto = nombreCompleto;
        this.grupoSemestre = grupoSemestre;
        this.nivelRiesgo = nivelRiesgo;
        this.promedio = promedio;
        this.asistenciaPorcentaje = asistenciaPorcentaje;
        this.unidadesReprobadas = unidadesReprobadas;
    }

    public Integer getIdInscripcion() { return idInscripcion; }
    public Integer getIdAlumno() { return idAlumno; }
    public String getMatricula() { return matricula; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getGrupoSemestre() { return grupoSemestre; }
    public String getNivelRiesgo() { return nivelRiesgo; }
    public BigDecimal getPromedio() { return promedio; }
    public BigDecimal getAsistenciaPorcentaje() { return asistenciaPorcentaje; }
    public int getUnidadesReprobadas() { return unidadesReprobadas; }
}