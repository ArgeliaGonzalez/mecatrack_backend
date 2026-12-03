package com.mecatrack.api.proyecto.modules.alumnos.application;

import com.mecatrack.api.proyecto.modules.alumnos.domain.model.AlumnoFicha;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.persistence.AlumnoRepository;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.AlumnoFichaResponse;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.mapper.AlumnoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetAlumnoFichaUseCase {

    private final AlumnoRepository repository;
    private final AlumnoMapper mapper;

    public GetAlumnoFichaUseCase(AlumnoRepository repository, AlumnoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AlumnoFichaResponse execute(Integer idInscripcion) {
        AlumnoFicha ficha = repository.findFichaByInscripcion(idInscripcion)
                .orElseThrow(() -> new IllegalArgumentException("Ficha no encontrada para inscripción ID: " + idInscripcion));
        return mapper.toFichaResponse(ficha);
    }
}