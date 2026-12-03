package com.mecatrack.api.proyecto.modules.alumnos.domain.model;

import java.math.BigDecimal;
import java.util.List;

public class AlumnoFicha {
    private Integer idInscripcion;
    private Integer idAlumno;
    private String matricula;
    private String nombreCompleto;
    private String carrera;
    private String grupoSemestre;
    private String periodoNombre;
    private String nivelRiesgo;
    private BigDecimal promedioGeneral;
    private BigDecimal unidad1;
    private BigDecimal unidad2;
    private BigDecimal unidad3;
    private BigDecimal unidad4;
    private BigDecimal unidad5;
    private BigDecimal unidad6;
    private BigDecimal asistenciaPorcentaje;
    private int totalAsistencias;
    private int totalAusencias;
    private String recomendacionIntervencion;
    private List<TrayectoriaSemestre> trayectoria;

    public AlumnoFicha(
            Integer idInscripcion,
            Integer idAlumno,
            String matricula,
            String nombreCompleto,
            String carrera,
            String grupoSemestre,
            String periodoNombre,
            String nivelRiesgo,
            BigDecimal promedioGeneral,
            BigDecimal unidad1,
            BigDecimal unidad2,
            BigDecimal unidad3,
            BigDecimal unidad4,
            BigDecimal unidad5,
            BigDecimal unidad6,
            BigDecimal asistenciaPorcentaje,
            int totalAsistencias,
            int totalAusencias,
            String recomendacionIntervencion,
            List<TrayectoriaSemestre> trayectoria
    ) {
        this.idInscripcion = idInscripcion;
        this.idAlumno = idAlumno;
        this.matricula = matricula;
        this.nombreCompleto = nombreCompleto;
        this.carrera = carrera;
        this.grupoSemestre = grupoSemestre;
        this.periodoNombre = periodoNombre;
        this.nivelRiesgo = nivelRiesgo;
        this.promedioGeneral = promedioGeneral;
        this.unidad1 = unidad1;
        this.unidad2 = unidad2;
        this.unidad3 = unidad3;
        this.unidad4 = unidad4;
        this.unidad5 = unidad5;
        this.unidad6 = unidad6;
        this.asistenciaPorcentaje = asistenciaPorcentaje;
        this.totalAsistencias = totalAsistencias;
        this.totalAusencias = totalAusencias;
        this.recomendacionIntervencion = recomendacionIntervencion;
        this.trayectoria = trayectoria;
    }

    public Integer getIdInscripcion() { return idInscripcion; }
    public Integer getIdAlumno() { return idAlumno; }
    public String getMatricula() { return matricula; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getCarrera() { return carrera; }
    public String getGrupoSemestre() { return grupoSemestre; }
    public String getPeriodoNombre() { return periodoNombre; }
    public String getNivelRiesgo() { return nivelRiesgo; }
    public BigDecimal getPromedioGeneral() { return promedioGeneral; }
    public BigDecimal getUnidad1() { return unidad1; }
    public BigDecimal getUnidad2() { return unidad2; }
    public BigDecimal getUnidad3() { return unidad3; }
    public BigDecimal getUnidad4() { return unidad4; }
    public BigDecimal getUnidad5() { return unidad5; }
    public BigDecimal getUnidad6() { return unidad6; }
    public BigDecimal getAsistenciaPorcentaje() { return asistenciaPorcentaje; }
    public int getTotalAsistencias() { return totalAsistencias; }
    public int getTotalAusencias() { return totalAusencias; }
    public String getRecomendacionIntervencion() { return recomendacionIntervencion; }
    public List<TrayectoriaSemestre> getTrayectoria() { return trayectoria; }
}