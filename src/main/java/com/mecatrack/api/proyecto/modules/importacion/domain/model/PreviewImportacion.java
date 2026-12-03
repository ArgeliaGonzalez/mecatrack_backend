package com.mecatrack.api.proyecto.modules.importacion.domain.model;

import java.util.List;

public class PreviewImportacion {
    private String nombreArchivo;
    private String formatoArchivo;
    private List<String> columnasDetectadas;
    private int totalFilasValidas;
    private List<String> advertencias;
    private List<FilaImportacionAlumno> filas;

    public PreviewImportacion(
            String nombreArchivo,
            String formatoArchivo,
            List<String> columnasDetectadas,
            int totalFilasValidas,
            List<String> advertencias,
            List<FilaImportacionAlumno> filas
    ) {
        this.nombreArchivo = nombreArchivo;
        this.formatoArchivo = formatoArchivo;
        this.columnasDetectadas = columnasDetectadas;
        this.totalFilasValidas = totalFilasValidas;
        this.advertencias = advertencias;
        this.filas = filas;
    }

    public String getNombreArchivo() { return nombreArchivo; }
    public String getFormatoArchivo() { return formatoArchivo; }
    public List<String> getColumnasDetectadas() { return columnasDetectadas; }
    public int getTotalFilasValidas() { return totalFilasValidas; }
    public List<String> getAdvertencias() { return advertencias; }
    public List<FilaImportacionAlumno> getFilas() { return filas; }
}
