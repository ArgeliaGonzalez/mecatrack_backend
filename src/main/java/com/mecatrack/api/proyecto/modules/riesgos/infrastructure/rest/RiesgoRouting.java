package com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.riesgos.application.GetIndicadoresRiesgoUseCase;
import com.mecatrack.api.proyecto.modules.riesgos.application.RegistrarReporteUseCase;
import com.mecatrack.api.proyecto.modules.riesgos.application.SendAlertaRiesgoUseCase;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.IndicadoresRiesgoResponse;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.RegistrarReporteRequest;
import com.mecatrack.api.proyecto.modules.riesgos.infrastructure.rest.dto.SendAlertaRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/riesgos")
public class RiesgoRouting {

    private final GetIndicadoresRiesgoUseCase getIndicadoresUseCase;
    private final SendAlertaRiesgoUseCase sendAlertaUseCase;
    private final RegistrarReporteUseCase registrarReporteUseCase;

    public RiesgoRouting(
            GetIndicadoresRiesgoUseCase getIndicadoresUseCase,
            SendAlertaRiesgoUseCase sendAlertaUseCase,
            RegistrarReporteUseCase registrarReporteUseCase
    ) {
        this.getIndicadoresUseCase = getIndicadoresUseCase;
        this.sendAlertaUseCase = sendAlertaUseCase;
        this.registrarReporteUseCase = registrarReporteUseCase;
    }

    @GetMapping("/grupo/{idMateriaGrupo}")
    public IndicadoresRiesgoResponse getIndicadores(
            @PathVariable Integer idMateriaGrupo,
            @RequestParam(required = false) String nivel
    ) {
        return getIndicadoresUseCase.execute(idMateriaGrupo, nivel);
    }

    @PostMapping("/alertas")
    @ResponseStatus(HttpStatus.CREATED)
    public void sendAlerta(@Valid @RequestBody SendAlertaRequest request) {
        sendAlertaUseCase.execute(request);
    }

    @PostMapping("/reportes")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrarReporte(@Valid @RequestBody RegistrarReporteRequest request) {
        registrarReporteUseCase.execute(request);
    }
}
