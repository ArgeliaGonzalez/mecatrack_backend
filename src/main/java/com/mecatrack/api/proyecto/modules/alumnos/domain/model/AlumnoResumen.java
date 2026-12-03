package com.mecatrack.api.proyecto.modules.alumnos.domain.model;

import java.math.BigDecimal;

public class AlumnoResumen {
    private Integer idInscripcion;
    private Integer idAlumno;
    private String matricula;
    private String nombreCompleto;
    private String grupoSemestre;
    private BigDecimal asistenciaPorcentaje;
    private BigDecimal promedioParcial;
    private BigDecimal unidad1;
    private BigDecimal unidad2;
    private BigDecimal unidad3;
    private BigDecimal unidad4;
    private BigDecimal unidad5;
    private BigDecimal unidad6;
    private int unidadesReprobadas;
    private String nivelRiesgo;

    public AlumnoResumen(
            Integer idInscripcion,
            Integer idAlumno,
            String matricula,
            String nombreCompleto,
            String grupoSemestre,
            BigDecimal asistenciaPorcentaje,
            BigDecimal promedioParcial,
            BigDecimal unidad1,
            BigDecimal unidad2,
            BigDecimal unidad3,
            BigDecimal unidad4,
            BigDecimal unidad5,
            BigDecimal unidad6,
            int unidadesReprobadas,
            String nivelRiesgo
    ) {
        this.idInscripcion = idInscripcion;
        this.idAlumno = idAlumno;
        this.matricula = matricula;
        this.nombreCompleto = nombreCompleto;
        this.grupoSemestre = grupoSemestre;
        this.asistenciaPorcentaje = asistenciaPorcentaje;
        this.promedioParcial = promedioParcial;
        this.unidad1 = unidad1;
        this.unidad2 = unidad2;
        this.unidad3 = unidad3;
        this.unidad4 = unidad4;
        this.unidad5 = unidad5;
        this.unidad6 = unidad6;
        this.unidadesReprobadas = unidadesReprobadas;
        this.nivelRiesgo = nivelRiesgo;
    }

    public Integer getIdInscripcion() { return idInscripcion; }
    public Integer getIdAlumno() { return idAlumno; }
    public String getMatricula() { return matricula; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getGrupoSemestre() { return grupoSemestre; }
    public BigDecimal getAsistenciaPorcentaje() { return asistenciaPorcentaje; }
    public BigDecimal getPromedioParcial() { return promedioParcial; }
    public BigDecimal getUnidad1() { return unidad1; }
    public BigDecimal getUnidad2() { return unidad2; }
    public BigDecimal getUnidad3() { return unidad3; }
    public BigDecimal getUnidad4() { return unidad4; }
    public BigDecimal getUnidad5() { return unidad5; }
    public BigDecimal getUnidad6() { return unidad6; }
    public int getUnidadesReprobadas() { return unidadesReprobadas; }
    public String getNivelRiesgo() { return nivelRiesgo; }
}
