package com.mecatrack.api.proyecto.modules.riesgos.application;

import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.persistence.RiesgoRepository;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.SendAlertaRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SendAlertaRiesgoUseCase {

    private final RiesgoRepository repository;

    public SendAlertaRiesgoUseCase(RiesgoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void execute(SendAlertaRequest req) {
        int semana = (req.semanaEvaluacion() == null) ? 4 : req.semanaEvaluacion();
        String recomendacion = (req.recomendacion() == null || req.recomendacion().isBlank())
                ? "Se recomienda canalización a Tutoría académica y seguimiento de unidades."
                : req.recomendacion();

        repository.insertAlerta(
                req.idInscripcion(),
                req.idUsuarioEmisor(),
                semana,
                req.nivelRiesgo(),
                req.factorPrincipal(),
                recomendacion
        );
    }
}
