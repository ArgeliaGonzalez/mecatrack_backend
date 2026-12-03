package com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto;

import java.util.List;

public record PerfilResponse(
        Integer idUsuario,
        String nombreCompleto,
        String correoAcademico,
        String departamento,
        String rol,
        boolean cuentaVerificada,
        String periodoActivo,
        int materiasAsignadas,
        long alumnosAtendidos,
        long alertasAbiertas,
        List<MateriaCargaResponse> cargaAcademica
) {}