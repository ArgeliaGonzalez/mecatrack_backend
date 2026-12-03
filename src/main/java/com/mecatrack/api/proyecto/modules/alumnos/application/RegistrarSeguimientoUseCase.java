package com.mecatrack.api.proyecto.modules.alumnos.application;

import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.persistence.AlumnoRepository;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.RegistrarSeguimientoRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarSeguimientoUseCase {

    private final AlumnoRepository repository;

    public RegistrarSeguimientoUseCase(AlumnoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void execute(Integer idInscripcion, RegistrarSeguimientoRequest req) {
        repository.insertSeguimiento(idInscripcion, req.idUsuarioDocente(), req.tipoSeguimiento(), req.notas());
    }
}
