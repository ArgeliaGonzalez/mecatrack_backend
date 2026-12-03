package com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrearGrupoRequest(
        @NotNull Integer idUsuario,
        @NotBlank String nombreMateria,
        @NotBlank String grupoSemestre,
        String carrera,
        Integer numeroUnidades
) {}
