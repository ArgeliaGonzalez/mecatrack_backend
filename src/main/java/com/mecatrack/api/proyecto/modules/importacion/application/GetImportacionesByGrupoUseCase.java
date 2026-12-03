package com.mecatrack.api.proyecto.modules.importacion.application;

import com.mecatrack.api.proyecto.modules.importacion.infrastructure.persistence.ImportacionRepository;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.ImportacionResponse;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.mapper.ImportacionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetImportacionesByGrupoUseCase {

    private final ImportacionRepository repository;
    private final ImportacionMapper mapper;

    public GetImportacionesByGrupoUseCase(ImportacionRepository repository, ImportacionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ImportacionResponse> execute(Integer idMateriaGrupo) {
        return repository.findByGrupo(idMateriaGrupo)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }
}
