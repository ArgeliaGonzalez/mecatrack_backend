package com.mecatrack.api.proyecto.modules.alumnos.domain.model;

import java.math.BigDecimal;

public class TrayectoriaSemestre {
    private Integer numeroSemestre;
    private BigDecimal promedioSemestre;

    public TrayectoriaSemestre(Integer numeroSemestre, BigDecimal promedioSemestre) {
        this.numeroSemestre = numeroSemestre;
        this.promedioSemestre = promedioSemestre;
    }

    public Integer getNumeroSemestre() { return numeroSemestre; }
    public BigDecimal getPromedioSemestre() { return promedioSemestre; }
}
