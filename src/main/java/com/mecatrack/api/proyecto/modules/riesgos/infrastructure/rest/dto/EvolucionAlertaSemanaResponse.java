package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto;

public record EvolucionAlertaSemanaResponse(
        Integer semana,
        String etiquetaSemana,
        long riesgoAlto,
        long riesgoMedio
) {}
