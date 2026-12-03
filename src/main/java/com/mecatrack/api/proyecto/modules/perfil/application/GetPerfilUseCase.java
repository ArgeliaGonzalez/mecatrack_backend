package com.mecatrack.api.proyecto.modules.perfil.application;

import com.mecatrack.api.proyecto.modules.perfil.domain.model.PerfilDocente;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.persistence.PerfilRepository;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.PerfilResponse;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.mapper.PerfilMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetPerfilUseCase {

    private final PerfilRepository repository;
    private final PerfilMapper mapper;

    public GetPerfilUseCase(PerfilRepository repository, PerfilMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public PerfilResponse execute(Integer idUsuario) {
        PerfilDocente perfil = repository.findPerfilById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Docente no encontrado con ID: " + idUsuario));
        return mapper.toResponse(perfil);
    }
}