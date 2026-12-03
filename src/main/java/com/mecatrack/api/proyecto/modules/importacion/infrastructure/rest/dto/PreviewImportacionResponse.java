package com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto;

import java.util.List;

public record PreviewImportacionResponse(
        String nombreArchivo,
        String formatoArchivo,
        List<String> columnasDetectadas,
        int totalFilasValidas,
        List<String> advertencias,
        List<FilaImportacionRequest> filas
) {}