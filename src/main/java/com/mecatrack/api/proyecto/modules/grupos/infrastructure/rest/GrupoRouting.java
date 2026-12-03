package com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.grupos.application.CrearGrupoUseCase;
import com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest.dto.CrearGrupoRequest;
import com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest.dto.GrupoResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grupos")
public class GrupoRouting {

    private final CrearGrupoUseCase crearGrupoUseCase;

    public GrupoRouting(CrearGrupoUseCase crearGrupoUseCase) {
        this.crearGrupoUseCase = crearGrupoUseCase;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GrupoResponse crear(@Valid @RequestBody CrearGrupoRequest request) {
        return crearGrupoUseCase.execute(request);
    }
}
