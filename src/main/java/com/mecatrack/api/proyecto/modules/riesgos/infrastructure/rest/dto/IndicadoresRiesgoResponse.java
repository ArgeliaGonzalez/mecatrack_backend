package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto;

import java.util.List;

public record IndicadoresRiesgoResponse(
        Integer idMateriaGrupo,
        long riesgoAltoCount,
        long riesgoMedioCount,
        long asistenciaCriticaCount,
        long unidadesReprobadasTotal,
        List<FactorRiesgoResponse> factoresRiesgo,
        List<EvolucionAlertaSemanaResponse> evolucionSemanal,
        List<AlumnoAtencionResponse> alumnosAtencion
) {}
