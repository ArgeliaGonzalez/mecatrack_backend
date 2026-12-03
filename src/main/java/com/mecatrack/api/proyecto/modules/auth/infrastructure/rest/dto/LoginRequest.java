package com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank @Email String correoAcademico,
        @NotBlank String password,
        String rol
) {}