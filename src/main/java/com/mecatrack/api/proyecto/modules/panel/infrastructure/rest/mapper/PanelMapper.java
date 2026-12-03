package com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.mapper;

import com.mecatrack.api.proyecto.modules.panel.domain.model.PanelRendimiento;
import com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PanelMapper {

    public PanelRendimientoResponse toResponse(PanelRendimiento panel) {
        List<DistribucionUnidadResponse> dist = panel.getDistribucionPorUnidad().stream()
                .map(d -> new DistribucionUnidadResponse(
                        d.getNumeroUnidad(), d.getNombreTema(), d.getAprobados(), d.getRegulares(), d.getReprobados()
                ))
                .toList();

        List<UnidadReprobacionResponse> reprob = panel.getUnidadesMayorReprobacion().stream()
                .map(u -> new UnidadReprobacionResponse(
                        u.getNumeroUnidad(), u.getNombreTema(), u.getAlumnosReprobados(), u.getPorcentajeReprobacion()
                ))
                .toList();

        List<AccionPrioritariaResponse> acciones = panel.getAccionesPrioritarias().stream()
                .map(a -> new AccionPrioritariaResponse(
                        a.getIdAccion(), a.getTitulo(), a.getDescripcion(), a.getSeveridad(), a.isResuelta()
                ))
                .toList();

        return new PanelRendimientoResponse(
                panel.getIdMateriaGrupo(),
                panel.getNombreMateria(),
                panel.getGrupoSemestre(),
                panel.getNombrePeriodo(),
                panel.getTotalAlumnos(),
                panel.getPromedioGeneral(),
                panel.getAlumnosEnRiesgo(),
                panel.getRegularesDestacados(),
                panel.getPorcentajeEnRegla(),
                panel.getPorcentajeEnRiesgo(),
                panel.getPorcentajeReprobados(),
                dist,
                reprob,
                acciones
        );
    }
}
