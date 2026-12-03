package com.mecatrack.api.proyecto.modules.grupos.application;

import com.mecatrack.api.proyecto.modules.grupos.infrastructure.persistence.GrupoRepository;
import com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest.dto.CrearGrupoRequest;
import com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest.dto.GrupoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CrearGrupoUseCase {

    private final GrupoRepository repository;

    public CrearGrupoUseCase(GrupoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public GrupoResponse execute(CrearGrupoRequest req) {
        int unidades = req.numeroUnidades() != null ? req.numeroUnidades() : 3;
        var ref = repository.findOrCreate(
                req.idUsuario(), req.carrera(), req.nombreMateria(), req.grupoSemestre(), unidades);
        return new GrupoResponse(ref.idMateriaGrupo(), ref.nombreMateria(), ref.grupoSemestre(), ref.creado());
    }
}
