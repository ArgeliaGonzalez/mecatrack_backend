package com.mecatrack.api.proyecto.modules.riesgos.application;

import com.mecatrack.api.proyecto.modules.riesgos.domain.model.IndicadoresRiesgo;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.persistence.RiesgoRepository;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.IndicadoresRiesgoResponse;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.mapper.RiesgoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetIndicadoresRiesgoUseCase {

    private final RiesgoRepository repository;
    private final RiesgoMapper mapper;

    public GetIndicadoresRiesgoUseCase(RiesgoRepository repository, RiesgoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public IndicadoresRiesgoResponse execute(Integer idMateriaGrupo, String nivel) {
        IndicadoresRiesgo domain = repository.findIndicadoresByGrupo(idMateriaGrupo, nivel);
        return mapper.toResponse(domain);
    }
}
