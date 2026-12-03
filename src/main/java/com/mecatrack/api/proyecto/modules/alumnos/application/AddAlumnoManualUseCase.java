package com.mecatrack.api.proyecto.modules.alumnos.application;

import com.mecatrack.api.proyecto.modules.alumnos.domain.model.AlumnoResumen;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.persistence.AlumnoRepository;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.AddAlumnoManualRequest;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.dto.AlumnoResumenResponse;
import com.mecatrack.api.proyecto.modules.alumnos.infrastructure.rest.mapper.AlumnoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class AddAlumnoManualUseCase {

    private final AlumnoRepository repository;
    private final AlumnoMapper mapper;

    public AddAlumnoManualUseCase(AlumnoRepository repository, AlumnoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public AlumnoResumenResponse execute(AddAlumnoManualRequest req) {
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

        String riesgo = calcularRiesgo(promedio, req.asistenciaPorcentaje(), reprobadas);

        AlumnoResumen guardado = repository.insertManual(
                req.matricula(),
                req.nombreCompleto(),
                req.idMateriaGrupo(),
                unidades,
                req.asistenciaPorcentaje(),
                promedio,
                reprobadas,
                riesgo
        );
        return mapper.toResumenResponse(guardado);
    }

    private String calcularRiesgo(BigDecimal promedio, BigDecimal asistencia, int reprobadas) {
        boolean asistConocida = asistencia != null;
        BigDecimal promSafe = promedio != null ? promedio : BigDecimal.ZERO;
        if (reprobadas >= 2
                || promSafe.compareTo(BigDecimal.valueOf(70)) < 0
                || (asistConocida && asistencia.compareTo(BigDecimal.valueOf(75)) < 0)) {
            return "Alto";
        }
        if (reprobadas == 1
                || (asistConocida && asistencia.compareTo(BigDecimal.valueOf(80)) < 0)
                || promSafe.compareTo(BigDecimal.valueOf(80)) < 0) {
            return "Medio";
        }
        return "Bajo";
    }
}