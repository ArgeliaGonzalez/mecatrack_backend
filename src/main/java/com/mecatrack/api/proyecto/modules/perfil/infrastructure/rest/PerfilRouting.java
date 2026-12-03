package com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.perfil.application.GetPerfilUseCase;
import com.mecatrack.api.proyecto.modules.perfil.application.UpdatePerfilUseCase;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.PerfilResponse;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.UpdatePerfilRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/perfil")
public class PerfilRouting {

    private final GetPerfilUseCase getPerfilUseCase;
    private final UpdatePerfilUseCase updatePerfilUseCase;

    public PerfilRouting(GetPerfilUseCase getPerfilUseCase, UpdatePerfilUseCase updatePerfilUseCase) {
        this.getPerfilUseCase = getPerfilUseCase;
        this.updatePerfilUseCase = updatePerfilUseCase;
    }

    @GetMapping("/{idUsuario}")
    public PerfilResponse getById(@PathVariable Integer idUsuario) {
        return getPerfilUseCase.execute(idUsuario);
    }

    @PutMapping("/{idUsuario}")
    public PerfilResponse update(@PathVariable Integer idUsuario, @Valid @RequestBody UpdatePerfilRequest request) {
        return updatePerfilUseCase.execute(idUsuario, request);
    }
}
