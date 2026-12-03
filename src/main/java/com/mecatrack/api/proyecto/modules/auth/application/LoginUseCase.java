package com.mecatrack.api.proyecto.modules.auth.application;

import com.mecatrack.api.proyecto.modules.auth.domain.model.Docente;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.persistence.DocenteRepository;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.AuthResponse;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.LoginRequest;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.mapper.DocenteMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginUseCase {

    private final DocenteRepository repository;
    private final DocenteMapper mapper;

    public LoginUseCase(DocenteRepository repository, DocenteMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public AuthResponse execute(LoginRequest request) {
        Docente docente = repository.findByCorreo(request.correoAcademico())
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas."));

        String esperada = "{noop}" + request.password();
        if (!esperada.equals(docente.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales inválidas.");
        }

        return mapper.toResponse(docente, "Inicio de sesión exitoso.");
    }
}
