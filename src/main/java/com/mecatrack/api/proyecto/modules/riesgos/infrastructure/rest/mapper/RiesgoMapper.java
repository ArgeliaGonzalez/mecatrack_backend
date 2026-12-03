package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.mapper;

import com.mecatrack.api.proyecto.modules.riesgos.domain.model.IndicadoresRiesgo;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RiesgoMapper {

    public IndicadoresRiesgoResponse toResponse(IndicadoresRiesgo domain) {
        List<FactorRiesgoResponse> factores = domain.getFactoresRiesgo().stream()
                .map(f -> new FactorRiesgoResponse(f.getFactor(), f.getAlumnosAfectados()))
                .toList();

        List<EvolucionAlertaSemanaResponse> evolucion = domain.getEvolucionSemanal().stream()
                .map(e -> new EvolucionAlertaSemanaResponse(
                        e.getSemana(), e.getEtiquetaSemana(), e.getRiesgoAlto(), e.getRiesgoMedio()
                ))
                .toList();

        List<AlumnoAtencionResponse> alumnos = domain.getAlumnosAtencion().stream()
                .map(a -> new AlumnoAtencionResponse(
                        a.getIdInscripcion(),
                        a.getIdAlumno(),
                        a.getMatricula(),
                        a.getNombreCompleto(),
                        a.getGrupoSemestre(),
                        a.getNivelRiesgo(),
                        a.getPromedio(),
                        null, null, null, null, null, null,
                        a.getAsistenciaPorcentaje(),
                        a.getUnidadesReprobadas()
                ))
                .toList();

        return new IndicadoresRiesgoResponse(
                domain.getIdMateriaGrupo(),
                domain.getRiesgoAltoCount(),
                domain.getRiesgoMedioCount(),
                domain.getAsistenciaCriticaCount(),
                domain.getUnidadesReprobadasTotal(),
                factores,
                evolucion,
                alumnos
        );
    }
}