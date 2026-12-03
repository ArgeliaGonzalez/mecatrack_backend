package com.mecatrack.api.proyecto.modules.panel.domain.model;

public class DistribucionUnidad {
    private Integer numeroUnidad;
    private String nombreTema;
    private long aprobados;
    private long regulares;
    private long reprobados;

    public DistribucionUnidad(Integer numeroUnidad, String nombreTema, long aprobados, long regulares, long reprobados) {
        this.numeroUnidad = numeroUnidad;
        this.nombreTema = nombreTema;
        this.aprobados = aprobados;
        this.regulares = regulares;
        this.reprobados = reprobados;
    }

    public Integer getNumeroUnidad() { return numeroUnidad; }
    public String getNombreTema() { return nombreTema; }
    public long getAprobados() { return aprobados; }
    public long getRegulares() { return regulares; }
    public long getReprobados() { return reprobados; }
}