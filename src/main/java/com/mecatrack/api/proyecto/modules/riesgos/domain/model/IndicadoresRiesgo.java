package com.mecatrack.api.proyecto.modules.riesgos.domain.model;

import java.util.List;

public class IndicadoresRiesgo {
    private Integer idMateriaGrupo;
    private long riesgoAltoCount;
    private long riesgoMedioCount;
    private long asistenciaCriticaCount;
    private long unidadesReprobadasTotal;
    private List<FactorRiesgoItem> factoresRiesgo;
    private List<EvolucionAlertaSemana> evolucionSemanal;
    private List<AlumnoAtencion> alumnosAtencion;

    public IndicadoresRiesgo(
            Integer idMateriaGrupo,
            long riesgoAltoCount,
            long riesgoMedioCount,
            long asistenciaCriticaCount,
            long unidadesReprobadasTotal,
            List<FactorRiesgoItem> factoresRiesgo,
            List<EvolucionAlertaSemana> evolucionSemanal,
            List<AlumnoAtencion> alumnosAtencion
    ) {
        this.idMateriaGrupo = idMateriaGrupo;
        this.riesgoAltoCount = riesgoAltoCount;
        this.riesgoMedioCount = riesgoMedioCount;
        this.asistenciaCriticaCount = asistenciaCriticaCount;
        this.unidadesReprobadasTotal = unidadesReprobadasTotal;
        this.factoresRiesgo = factoresRiesgo;
        this.evolucionSemanal = evolucionSemanal;
        this.alumnosAtencion = alumnosAtencion;
    }

    public Integer getIdMateriaGrupo() { return idMateriaGrupo; }
    public long getRiesgoAltoCount() { return riesgoAltoCount; }
    public long getRiesgoMedioCount() { return riesgoMedioCount; }
    public long getAsistenciaCriticaCount() { return asistenciaCriticaCount; }
    public long getUnidadesReprobadasTotal() { return unidadesReprobadasTotal; }
    public List<FactorRiesgoItem> getFactoresRiesgo() { return factoresRiesgo; }
    public List<EvolucionAlertaSemana> getEvolucionSemanal() { return evolucionSemanal; }
    public List<AlumnoAtencion> getAlumnosAtencion() { return alumnosAtencion; }
}