package com.mecatrack.api.proyecto.modules.perfil.application;

import com.mecatrack.api.proyecto.modules.perfil.domain.model.PerfilDocente;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.persistence.PerfilRepository;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.PerfilResponse;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.UpdatePerfilRequest;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.mapper.PerfilMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdatePerfilUseCase {

    private final PerfilRepository repository;
    private final PerfilMapper mapper;

    public UpdatePerfilUseCase(PerfilRepository repository, PerfilMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public PerfilResponse execute(Integer idUsuario, UpdatePerfilRequest request) {
        if (repository.findPerfilById(idUsuario).isEmpty()) {
            throw new IllegalArgumentException("Docente no encontrado con ID: " + idUsuario);
        }
        if (repository.existsCorreoEnOtroUsuario(request.correoAcademico(), idUsuario)) {
            throw new IllegalArgumentException("Ese correo institucional ya pertenece a otro usuario.");
        }

        repository.updateDatosBasicos(
                idUsuario,
                request.nombreCompleto(),
                request.correoAcademico(),
                request.departamento()
        );

        PerfilDocente actualizado = repository.findPerfilById(idUsuario).orElseThrow();
        return mapper.toResponse(actualizado);
    }
}
