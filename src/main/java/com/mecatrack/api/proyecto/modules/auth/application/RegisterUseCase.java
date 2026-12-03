package com.mecatrack.api.proyecto.modules.auth.application;

import com.mecatrack.api.proyecto.modules.auth.domain.model.Docente;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.persistence.DocenteRepository;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.AuthResponse;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.RegisterRequest;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.mapper.DocenteMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUseCase {

    private final DocenteRepository repository;
    private final DocenteMapper mapper;

    public RegisterUseCase(DocenteRepository repository, DocenteMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public AuthResponse execute(RegisterRequest request) {
        if (repository.existsByCorreo(request.correoAcademico())) {
            throw new IllegalArgumentException("El correo académico ya está registrado.");
        }
        String hash = "{noop}" + request.password();
        Docente guardado = repository.save(mapper.toDomain(request, hash));
        return mapper.toResponse(guardado, "Cuenta académica creada correctamente.");
    }
}
