package com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest;

import com.mecatrack.api.proyecto.modules.alumnos.application.*;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alumnos")
public class AlumnoRouting {

    private final GetAlumnosByGrupoUseCase getAlumnosByGrupoUseCase;
    private final AddAlumnoManualUseCase addAlumnoManualUseCase;
    private final UpdateCalificacionesAlumnoUseCase updateCalificacionesAlumnoUseCase;
    private final GetAlumnoFichaUseCase getAlumnoFichaUseCase;
    private final RegistrarSeguimientoUseCase registrarSeguimientoUseCase;

    public AlumnoRouting(
            GetAlumnosByGrupoUseCase getAlumnosByGrupoUseCase,
            AddAlumnoManualUseCase addAlumnoManualUseCase,
            UpdateCalificacionesAlumnoUseCase updateCalificacionesAlumnoUseCase,
            GetAlumnoFichaUseCase getAlumnoFichaUseCase,
            RegistrarSeguimientoUseCase registrarSeguimientoUseCase
    ) {
        this.getAlumnosByGrupoUseCase = getAlumnosByGrupoUseCase;
        this.addAlumnoManualUseCase = addAlumnoManualUseCase;
        this.updateCalificacionesAlumnoUseCase = updateCalificacionesAlumnoUseCase;
        this.getAlumnoFichaUseCase = getAlumnoFichaUseCase;
        this.registrarSeguimientoUseCase = registrarSeguimientoUseCase;
    }

    @GetMapping("/grupo/{idMateriaGrupo}")
    public List<AlumnoResumenResponse> getByGrupo(
            @PathVariable Integer idMateriaGrupo,
            @RequestParam(required = false) String riesgo,
            @RequestParam(required = false) String q
    ) {
        return getAlumnosByGrupoUseCase.execute(idMateriaGrupo, riesgo, q);
    }

    @PostMapping("/manual")
    @ResponseStatus(HttpStatus.CREATED)
    public AlumnoResumenResponse addManual(@Valid @RequestBody AddAlumnoManualRequest request) {
        return addAlumnoManualUseCase.execute(request);
    }

    @PutMapping("/{idInscripcion}/calificaciones")
    public AlumnoResumenResponse updateCalificaciones(
            @PathVariable Integer idInscripcion,
            @Valid @RequestBody UpdateCalificacionesRequest request
    ) {
        return updateCalificacionesAlumnoUseCase.execute(idInscripcion, request);
    }

    @GetMapping("/{idInscripcion}/ficha")
    public AlumnoFichaResponse getFicha(@PathVariable Integer idInscripcion) {
        return getAlumnoFichaUseCase.execute(idInscripcion);
    }

    @PostMapping("/{idInscripcion}/seguimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrarSeguimiento(
            @PathVariable Integer idInscripcion,
            @Valid @RequestBody RegistrarSeguimientoRequest request
    ) {
        registrarSeguimientoUseCase.execute(idInscripcion, request);
    }
}
