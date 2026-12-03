package com.mecatrack.api.proyecto.modules.importacion.application;

import com.mecatrack.api.proyecto.modules.grupos.infrastructure.persistence.GrupoRepository;
import com.mecatrack.api.proyecto.modules.importacion.domain.model.FilaImportacionAlumno;
import com.mecatrack.api.proyecto.modules.importacion.domain.model.ImportacionRegistro;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.persistence.ImportacionRepository;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.ConfirmarImportacionRequest;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.ImportacionResponse;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.mapper.ImportacionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class ConfirmarImportacionUseCase {

    private final ImportacionRepository repository;
    private final ImportacionMapper mapper;
    private final GrupoRepository grupoRepository;

    public ConfirmarImportacionUseCase(ImportacionRepository repository, ImportacionMapper mapper,
                                       GrupoRepository grupoRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.grupoRepository = grupoRepository;
    }

    @Transactional
    public ImportacionResponse execute(ConfirmarImportacionRequest req) {
        String formato = req.formatoArchivo().trim().toUpperCase();
        if (!"XLSX".equals(formato) && !"CSV".equals(formato)) {
            throw new IllegalArgumentException("Formato no válido. Use XLSX o CSV.");
        }

        int unidadesArchivo = Math.max(3, req.numeroUnidades() != null ? req.numeroUnidades() : 0);
        for (var f : req.filas()) {
            if (f.unidad6() != null) unidadesArchivo = Math.max(unidadesArchivo, 6);
            else if (f.unidad5() != null) unidadesArchivo = Math.max(unidadesArchivo, 5);
            else if (f.unidad4() != null) unidadesArchivo = Math.max(unidadesArchivo, 4);
        }

        Integer idMateriaGrupo = req.idMateriaGrupo();
        if (idMateriaGrupo == null) {
            if (req.nombreMateria() == null || req.nombreMateria().isBlank()
                    || req.grupoSemestre() == null || req.grupoSemestre().isBlank()) {
                throw new IllegalArgumentException(
                        "Indica el grupo destino o la materia y el grupo del archivo para crearlo.");
            }
            idMateriaGrupo = grupoRepository.findOrCreate(
                    req.idUsuario(), req.carrera(), req.nombreMateria(), req.grupoSemestre(), unidadesArchivo
            ).idMateriaGrupo();
        } else {
            if (!grupoRepository.perteneceADocente(idMateriaGrupo, req.idUsuario())) {
                throw new IllegalArgumentException("El grupo indicado no existe o no pertenece a este docente.");
            }
            grupoRepository.ensureUnidades(idMateriaGrupo, unidadesArchivo);
        }

        int procesados = 0;
        for (var filaReq : req.filas()) {
            FilaImportacionAlumno fila = mapper.toFilaDomain(filaReq);
            List<BigDecimal> unidades = Arrays.asList(
                    fila.getUnidad1(),
                    fila.getUnidad2(),
                    fila.getUnidad3(),
                    fila.getUnidad4(),
                    fila.getUnidad5(),
                    fila.getUnidad6()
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

            String riesgo = calcularRiesgo(promedio, fila.getAsistenciaPorcentaje(), reprobadas);
            repository.upsertAlumnoCalificaciones(idMateriaGrupo, fila, promedio, reprobadas, riesgo);
            procesados++;
        }

        ImportacionRegistro registro = repository.saveBitacora(
                req.idUsuario(),
                idMateriaGrupo,
                req.nombreArchivo(),
                formato,
                "Confirmada",
                procesados
        );

        return mapper.toResponse(registro);
    }

    private String calcularRiesgo(BigDecimal promedio, BigDecimal asistencia, int reprobadas) {
        boolean asistConocida = asistencia != null;
        BigDecimal promSafe = promedio != null ? promedio : BigDecimal.ZERO;

        // Asistencia desconocida (acta sin asistencia): no se evalúa, en lugar de tomarla como 0 %.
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