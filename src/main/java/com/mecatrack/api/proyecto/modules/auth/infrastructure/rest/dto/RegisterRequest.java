package com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String nombreCompleto,
        @NotBlank @Email String correoAcademico,
        String departamento,
        @NotBlank @Size(min = 6) String password,
        String rol
) {}
