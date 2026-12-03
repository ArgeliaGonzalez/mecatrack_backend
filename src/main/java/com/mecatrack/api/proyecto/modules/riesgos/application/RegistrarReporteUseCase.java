package com.mecatrack.api.proyecto.modules.riesgos.application;

import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.persistence.RiesgoRepository;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.RegistrarReporteRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarReporteUseCase {

    private final RiesgoRepository repository;

    public RegistrarReporteUseCase(RiesgoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void execute(RegistrarReporteRequest req) {
        repository.insertReporte(
                req.idUsuario(),
                req.idMateriaGrupo(),
                req.idAlumno(),
                req.tipoReporte()
        );
    }
}
