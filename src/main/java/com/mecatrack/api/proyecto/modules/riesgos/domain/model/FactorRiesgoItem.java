package com.mecatrack.api.proyecto.modules.riesgos.domain.model;

public class FactorRiesgoItem {
    private String factor;
    private long alumnosAfectados;

    public FactorRiesgoItem(String factor, long alumnosAfectados) {
        this.factor = factor;
        this.alumnosAfectados = alumnosAfectados;
    }

    public String getFactor() { return factor; }
    public long getAlumnosAfectados() { return alumnosAfectados; }
}
