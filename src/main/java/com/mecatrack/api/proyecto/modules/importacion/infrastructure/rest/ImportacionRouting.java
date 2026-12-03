package com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.importacion.application.ConfirmarImportacionUseCase;
import com.mecatrack.api.proyecto.modules.importacion.application.GetImportacionesByGrupoUseCase;
import com.mecatrack.api.proyecto.modules.importacion.application.PreviewArchivoImportacionUseCase;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.ConfirmarImportacionRequest;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.ImportacionResponse;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.PreviewImportacionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/importacion")
public class ImportacionRouting {

    private final PreviewArchivoImportacionUseCase previewUseCase;
    private final ConfirmarImportacionUseCase confirmarUseCase;
    private final GetImportacionesByGrupoUseCase getByGrupoUseCase;

    public ImportacionRouting(
            PreviewArchivoImportacionUseCase previewUseCase,
            ConfirmarImportacionUseCase confirmarUseCase,
            GetImportacionesByGrupoUseCase getByGrupoUseCase
    ) {
        this.previewUseCase = previewUseCase;
        this.confirmarUseCase = confirmarUseCase;
        this.getByGrupoUseCase = getByGrupoUseCase;
    }

    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PreviewImportacionResponse preview(@RequestParam("archivo") MultipartFile archivo) {
        return previewUseCase.execute(archivo);
    }

    @PostMapping("/confirmar")
    @ResponseStatus(HttpStatus.CREATED)
    public ImportacionResponse confirmar(@Valid @RequestBody ConfirmarImportacionRequest request) {
        return confirmarUseCase.execute(request);
    }

    @GetMapping("/grupo/{idMateriaGrupo}")
    public List<ImportacionResponse> getByGrupo(@PathVariable Integer idMateriaGrupo) {
        return getByGrupoUseCase.execute(idMateriaGrupo);
    }
}
