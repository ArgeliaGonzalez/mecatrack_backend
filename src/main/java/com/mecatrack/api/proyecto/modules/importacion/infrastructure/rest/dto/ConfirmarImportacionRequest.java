package com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ConfirmarImportacionRequest(
        @NotNull Integer idUsuario,
        Integer idMateriaGrupo,
        String nombreMateria,
        String grupoSemestre,
        String carrera,
        Integer numeroUnidades,
        @NotBlank String nombreArchivo,
        @NotBlank String formatoArchivo, // "XLSX" o "CSV"
        @NotEmpty @Valid List<FilaImportacionRequest> filas
) {}
