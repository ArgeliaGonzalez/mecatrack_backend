package com.mecatrack.api.proyecto.modules.importacion.domain.model;

import java.math.BigDecimal;

public class FilaImportacionAlumno {
    private String matricula;
    private String nombreCompleto;
    private BigDecimal unidad1;
    private BigDecimal unidad2;
    private BigDecimal unidad3;
    private BigDecimal unidad4;
    private BigDecimal unidad5;
    private BigDecimal unidad6;
    private BigDecimal asistenciaPorcentaje;

    public FilaImportacionAlumno(
            String matricula,
            String nombreCompleto,
            BigDecimal unidad1,
            BigDecimal unidad2,
            BigDecimal unidad3,
            BigDecimal unidad4,
            BigDecimal unidad5,
            BigDecimal unidad6,
            BigDecimal asistenciaPorcentaje
    ) {
        this.matricula = matricula;
        this.nombreCompleto = nombreCompleto;
        this.unidad1 = unidad1;
        this.unidad2 = unidad2;
        this.unidad3 = unidad3;
        this.unidad4 = unidad4;
        this.unidad5 = unidad5;
        this.unidad6 = unidad6;
        this.asistenciaPorcentaje = asistenciaPorcentaje;
    }

    public String getMatricula() { return matricula; }
    public String getNombreCompleto() { return nombreCompleto; }
    public BigDecimal getUnidad1() { return unidad1; }
    public BigDecimal getUnidad2() { return unidad2; }
    public BigDecimal getUnidad3() { return unidad3; }
    public BigDecimal getUnidad4() { return unidad4; }
    public BigDecimal getUnidad5() { return unidad5; }
    public BigDecimal getUnidad6() { return unidad6; }
    public BigDecimal getAsistenciaPorcentaje() { return asistenciaPorcentaje; }
}