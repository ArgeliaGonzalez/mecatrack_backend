package com.mecatrack.api.proyecto.modules.panel.domain.model;

import java.math.BigDecimal;

public class UnidadReprobacion {
    private Integer numeroUnidad;
    private String nombreTema;
    private long alumnosReprobados;
    private BigDecimal porcentajeReprobacion;

    public UnidadReprobacion(Integer numeroUnidad, String nombreTema, long alumnosReprobados, BigDecimal porcentajeReprobacion) {
        this.numeroUnidad = numeroUnidad;
        this.nombreTema = nombreTema;
        this.alumnosReprobados = alumnosReprobados;
        this.porcentajeReprobacion = porcentajeReprobacion;
    }

    public Integer getNumeroUnidad() { return numeroUnidad; }
    public String getNombreTema() { return nombreTema; }
    public long getAlumnosReprobados() { return alumnosReprobados; }
    public BigDecimal getPorcentajeReprobacion() { return porcentajeReprobacion; }
}