package com.mecatrack.api.proyecto.modules.riesgos.domain.model;

public class EvolucionAlertaSemana {
    private Integer semana;
    private String etiquetaSemana;
    private long riesgoAlto;
    private long riesgoMedio;

    public EvolucionAlertaSemana(Integer semana, String etiquetaSemana, long riesgoAlto, long riesgoMedio) {
        this.semana = semana;
        this.etiquetaSemana = etiquetaSemana;
        this.riesgoAlto = riesgoAlto;
        this.riesgoMedio = riesgoMedio;
    }

    public Integer getSemana() { return semana; }
    public String getEtiquetaSemana() { return etiquetaSemana; }
    public long getRiesgoAlto() { return riesgoAlto; }
    public long getRiesgoMedio() { return riesgoMedio; }
}
