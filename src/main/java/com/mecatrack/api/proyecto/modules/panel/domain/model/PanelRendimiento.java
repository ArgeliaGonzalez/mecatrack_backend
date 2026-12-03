package com.mecatrack.api.proyecto.modules.panel.domain.model;

import java.math.BigDecimal;
import java.util.List;

public class PanelRendimiento {
    private Integer idMateriaGrupo;
    private String nombreMateria;
    private String grupoSemestre;
    private String nombrePeriodo;
    private long totalAlumnos;
    private BigDecimal promedioGeneral;
    private long alumnosEnRiesgo;
    private long regularesDestacados;
    private BigDecimal porcentajeEnRegla;
    private BigDecimal porcentajeEnRiesgo;
    private BigDecimal porcentajeReprobados;
    private List<DistribucionUnidad> distribucionPorUnidad;
    private List<UnidadReprobacion> unidadesMayorReprobacion;
    private List<AccionPrioritaria> accionesPrioritarias;

    public PanelRendimiento(
            Integer idMateriaGrupo,
            String nombreMateria,
            String grupoSemestre,
            String nombrePeriodo,
            long totalAlumnos,
            BigDecimal promedioGeneral,
            long alumnosEnRiesgo,
            long regularesDestacados,
            BigDecimal porcentajeEnRegla,
            BigDecimal porcentajeEnRiesgo,
            BigDecimal porcentajeReprobados,
            List<DistribucionUnidad> distribucionPorUnidad,
            List<UnidadReprobacion> unidadesMayorReprobacion,
            List<AccionPrioritaria> accionesPrioritarias
    ) {
        this.idMateriaGrupo = idMateriaGrupo;
        this.nombreMateria = nombreMateria;
        this.grupoSemestre = grupoSemestre;
        this.nombrePeriodo = nombrePeriodo;
        this.totalAlumnos = totalAlumnos;
        this.promedioGeneral = promedioGeneral;
        this.alumnosEnRiesgo = alumnosEnRiesgo;
        this.regularesDestacados = regularesDestacados;
        this.porcentajeEnRegla = porcentajeEnRegla;
        this.porcentajeEnRiesgo = porcentajeEnRiesgo;
        this.porcentajeReprobados = porcentajeReprobados;
        this.distribucionPorUnidad = distribucionPorUnidad;
        this.unidadesMayorReprobacion = unidadesMayorReprobacion;
        this.accionesPrioritarias = accionesPrioritarias;
    }

    public Integer getIdMateriaGrupo() { return idMateriaGrupo; }
    public String getNombreMateria() { return nombreMateria; }
    public String getGrupoSemestre() { return grupoSemestre; }
    public String getNombrePeriodo() { return nombrePeriodo; }
    public long getTotalAlumnos() { return totalAlumnos; }
    public BigDecimal getPromedioGeneral() { return promedioGeneral; }
    public long getAlumnosEnRiesgo() { return alumnosEnRiesgo; }
    public long getRegularesDestacados() { return regularesDestacados; }
    public BigDecimal getPorcentajeEnRegla() { return porcentajeEnRegla; }
    public BigDecimal getPorcentajeEnRiesgo() { return porcentajeEnRiesgo; }
    public BigDecimal getPorcentajeReprobados() { return porcentajeReprobados; }
    public List<DistribucionUnidad> getDistribucionPorUnidad() { return distribucionPorUnidad; }
    public List<UnidadReprobacion> getUnidadesMayorReprobacion() { return unidadesMayorReprobacion; }
    public List<AccionPrioritaria> getAccionesPrioritarias() { return accionesPrioritarias; }
}
