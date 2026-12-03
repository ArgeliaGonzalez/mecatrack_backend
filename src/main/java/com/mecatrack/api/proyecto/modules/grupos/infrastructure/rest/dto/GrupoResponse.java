package com.mecatrack.api.proyecto.modules.grupos.infrastructure.rest.dto;

public record GrupoResponse(
        Integer idMateriaGrupo,
        String nombreMateria,
        String grupoSemestre,
        boolean creado
) {}
