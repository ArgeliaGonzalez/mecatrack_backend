package com.mecatrack.api.proyecto.modules.alumnos.application;

import com.mecatrack.api.proyecto.modules.alumnos.domain.model.AlumnoResumen;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.persistence.AlumnoRepository;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.AlumnoResumenResponse;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.UpdateCalificacionesRequest;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.mapper.AlumnoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class UpdateCalificacionesAlumnoUseCase {

    private final AlumnoRepository repository;
    private final AlumnoMapper mapper;

    public UpdateCalificacionesAlumnoUseCase(AlumnoRepository repository, AlumnoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public AlumnoResumenResponse execute(Integer idInscripcion, UpdateCalificacionesRequest req) {
        List<BigDecimal> unidades = Arrays.asList(
                req.unidad1(),
                req.unidad2(),
                req.unidad3(),
                req.unidad4(),
                req.unidad5(),
                req.unidad6()
        );

        List<BigDecimal> capturadas = unidades.stream()
                .filter(Objects::nonNull)
                .toList();

        BigDecimal promedio = capturadas.isEmpty()
                ? BigDecimal.ZERO
                : capturadas.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(capturadas.size()), 2, RoundingMode.HALF_UP);

        int reprobadas = (int) capturadas.stream()
                .filter(u -> u.compareTo(BigDecimal.valueOf(70)) < 0)
                .count();

        BigDecimal asistencia = req.asistenciaPorcentaje();
        boolean asistConocida = asistencia != null;

        String riesgo;
        if (reprobadas >= 2
                || promedio.compareTo(BigDecimal.valueOf(70)) < 0
                || (asistConocida && asistencia.compareTo(BigDecimal.valueOf(75)) < 0)) {
            riesgo = "Alto";
        } else if (reprobadas == 1
                || (asistConocida && asistencia.compareTo(BigDecimal.valueOf(80)) < 0)
                || promedio.compareTo(BigDecimal.valueOf(80)) < 0) {
            riesgo = "Medio";
        } else {
            riesgo = "Bajo";
        }

        AlumnoResumen actualizado = repository.updateCalificaciones(
                idInscripcion,
                unidades,
                req.asistenciaPorcentaje(),
                promedio,
                reprobadas,
                riesgo
        ).orElseThrow(() -> new IllegalArgumentException("Inscripción no encontrada con ID: " + idInscripcion));

        return mapper.toResumenResponse(actualizado);
    }
}