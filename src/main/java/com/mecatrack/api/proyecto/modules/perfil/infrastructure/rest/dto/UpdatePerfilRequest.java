package com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdatePerfilRequest(
        @NotBlank String nombreCompleto,
        @NotBlank @Email String correoAcademico,
        String departamento
) {}