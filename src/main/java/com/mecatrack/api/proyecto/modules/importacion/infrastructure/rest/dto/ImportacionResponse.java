package com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto;

import java.time.LocalDateTime;

public record ImportacionResponse(
        Integer idImportacion,
        Integer idUsuario,
        Integer idMateriaGrupo,
        String nombreArchivo,
        String formatoArchivo,
        String estadoImportacion,
        int registrosProcesados,
        LocalDateTime fechaImportacion
) {}
