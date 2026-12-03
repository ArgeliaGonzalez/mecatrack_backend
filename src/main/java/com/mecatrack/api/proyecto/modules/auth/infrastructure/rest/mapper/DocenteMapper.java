package com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.mapper;

import com.mecatrack.api.proyecto.modules.auth.domain.model.Docente;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.AuthResponse;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.RegisterRequest;
import org.springframework.stereotype.Component;

@Component
public class DocenteMapper {

    public Docente toDomain(RegisterRequest req, String passwordHash) {
        String rol = (req.rol() == null || req.rol().isBlank()) ? "Docente" : req.rol();
        return new Docente(
                null,
                req.nombreCompleto(),
                req.correoAcademico(),
                passwordHash,
                req.departamento(),
                rol,
                true
        );
    }

    public AuthResponse toResponse(Docente docente, String mensaje) {
        return new AuthResponse(
                docente.getIdUsuario(),
                docente.getNombreCompleto(),
                docente.getCorreoAcademico(),
                docente.getDepartamento(),
                docente.getRol(),
                mensaje
        );
    }
}
