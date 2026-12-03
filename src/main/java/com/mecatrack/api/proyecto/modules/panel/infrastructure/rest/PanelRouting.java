package com.mecatrack.api.proyecto.modules.panel.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.panel.application.GetPanelRendimientoUseCase;
import com.mecatrack.api.proyecto.modules.panel.infrastructure.rest.dto.PanelRendimientoResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/panel")
public class PanelRouting {

    private final GetPanelRendimientoUseCase getPanelRendimientoUseCase;

    public PanelRouting(GetPanelRendimientoUseCase getPanelRendimientoUseCase) {
        this.getPanelRendimientoUseCase = getPanelRendimientoUseCase;
    }

    @GetMapping("/grupo/{idMateriaGrupo}")
    public PanelRendimientoResponse getByGrupo(@PathVariable Integer idMateriaGrupo) {
        return getPanelRendimientoUseCase.execute(idMateriaGrupo);
    }
}
