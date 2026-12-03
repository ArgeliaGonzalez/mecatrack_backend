package com.mecatrack.api.proyecto.modules.panel.domain.model;

public class AccionPrioritaria {
    private Integer idAccion;
    private String titulo;
    private String descripcion;
    private String severidad;
    private boolean resuelta;

    public AccionPrioritaria(Integer idAccion, String titulo, String descripcion, String severidad, boolean resuelta) {
        this.idAccion = idAccion;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.severidad = severidad;
        this.resuelta = resuelta;
    }

    public Integer getIdAccion() { return idAccion; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getSeveridad() { return severidad; }
    public boolean isResuelta() { return resuelta; }
}