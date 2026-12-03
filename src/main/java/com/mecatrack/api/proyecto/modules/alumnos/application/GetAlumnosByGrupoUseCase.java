package com.mecatrack.api.proyecto.modules.alumnos.application;

import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.persistence.AlumnoRepository;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.AlumnoResumenResponse;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.mapper.AlumnoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAlumnosByGrupoUseCase {

    private final AlumnoRepository repository;
    private final AlumnoMapper mapper;

    public GetAlumnosByGrupoUseCase(AlumnoRepository repository, AlumnoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<AlumnoResumenResponse> execute(Integer idMateriaGrupo, String riesgo, String q) {
        return repository.findByGrupoFiltros(idMateriaGrupo, riesgo, q)
                .stream()
                .map(mapper::toResumenResponse)
                .toList();
    }
}
