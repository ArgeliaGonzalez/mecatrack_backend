package com.mecatrack.api.proyecto.modules.importacion.domain.model;

import java.time.LocalDateTime;

public class ImportacionRegistro {
    private Integer idImportacion;
    private Integer idUsuario;
    private Integer idMateriaGrupo;
    private String nombreArchivo;
    private String formatoArchivo;
    private String estadoImportacion;
    private int registrosProcesados;
    private LocalDateTime fechaImportacion;

    public ImportacionRegistro(
            Integer idImportacion,
            Integer idUsuario,
            Integer idMateriaGrupo,
            String nombreArchivo,
            String formatoArchivo,
            String estadoImportacion,
            int registrosProcesados,
            LocalDateTime fechaImportacion
    ) {
        this.idImportacion = idImportacion;
        this.idUsuario = idUsuario;
        this.idMateriaGrupo = idMateriaGrupo;
        this.nombreArchivo = nombreArchivo;
        this.formatoArchivo = formatoArchivo;
        this.estadoImportacion = estadoImportacion;
        this.registrosProcesados = registrosProcesados;
        this.fechaImportacion = fechaImportacion;
    }

    public Integer getIdImportacion() { return idImportacion; }
    public Integer getIdUsuario() { return idUsuario; }
    public Integer getIdMateriaGrupo() { return idMateriaGrupo; }
    public String getNombreArchivo() { return nombreArchivo; }
    public String getFormatoArchivo() { return formatoArchivo; }
    public String getEstadoImportacion() { return estadoImportacion; }
    public int getRegistrosProcesados() { return registrosProcesados; }
    public LocalDateTime getFechaImportacion() { return fechaImportacion; }
}