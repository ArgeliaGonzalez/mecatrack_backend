package com.mecatrack.api.proyecto.modules.panel.application;

import com.mecatrack.api.proyecto.modules.panel.domain.model.PanelRendimiento;
import com.mecatrack.api.proyecto.modules.panel.infrastructure.persistence.PanelRepository;
import com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto.PanelRendimientoResponse;
import com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.mapper.PanelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetPanelRendimientoUseCase {

    private final PanelRepository repository;
    private final PanelMapper mapper;

    public GetPanelRendimientoUseCase(PanelRepository repository, PanelMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PanelRendimientoResponse execute(Integer idMateriaGrupo) {
        PanelRendimiento panel = repository.findResumenByGrupo(idMateriaGrupo)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró información para el grupo ID: " + idMateriaGrupo));
        return mapper.toResponse(panel);
    }
}