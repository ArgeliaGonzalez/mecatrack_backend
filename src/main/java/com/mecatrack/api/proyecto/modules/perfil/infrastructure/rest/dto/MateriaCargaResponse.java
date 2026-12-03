package com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto;

public record MateriaCargaResponse(
        Integer idMateriaGrupo,
        String nombreMateria,
        String grupoSemestre,
        long totalAlumnos
) {}