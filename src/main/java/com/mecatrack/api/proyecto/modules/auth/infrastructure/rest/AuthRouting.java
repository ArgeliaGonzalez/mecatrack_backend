package com.mecatrack.api.proyecto.modules.auth.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.auth.application.LoginUseCase;
import com.mecatrack.api.proyecto.modules.auth.application.RegisterUseCase;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.AuthResponse;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.LoginRequest;
import com.mecatrack.api.proyecto.modules.auth.infrastructure.rest.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthRouting {

    private final LoginUseCase loginUseCase;
    private final RegisterUseCase registerUseCase;

    public AuthRouting(LoginUseCase loginUseCase, RegisterUseCase registerUseCase) {
        this.loginUseCase = loginUseCase;
        this.registerUseCase = registerUseCase;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return loginUseCase.execute(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return registerUseCase.execute(request);
    }
}
