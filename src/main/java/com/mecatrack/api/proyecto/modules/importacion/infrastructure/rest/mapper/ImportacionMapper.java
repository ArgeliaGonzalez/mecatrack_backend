package com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.mapper;

import com.mecatrack.api.proyecto.modules.importacion.domain.model.FilaImportacionAlumno;
import com.mecatrack.api.proyecto.modules.importacion.domain.model.ImportacionRegistro;
import com.mecatrack.api.proyecto.modules.importacion.domain.model.PreviewImportacion;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.FilaImportacionRequest;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.ImportacionResponse;
import com.mecatrack.api.proyecto.modules.importacion.infrastructure.rest.dto.PreviewImportacionResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ImportacionMapper {

    public FilaImportacionAlumno toFilaDomain(FilaImportacionRequest req) {
        String matricula = req.matricula() != null ? req.matricula().trim() : null;
        String nombreCompleto = req.nombreCompleto() != null ? req.nombreCompleto().trim() : null;

        return new FilaImportacionAlumno(
                matricula,
                nombreCompleto,
                req.unidad1(),
                req.unidad2(),
                req.unidad3(),
                req.unidad4(),
                req.unidad5(),
                req.unidad6(),
                req.asistenciaPorcentaje()
        );
    }

    public FilaImportacionRequest toFilaRequest(FilaImportacionAlumno f) {
        return new FilaImportacionRequest(
                f.getMatricula(),
                f.getNombreCompleto(),
                f.getUnidad1(),
                f.getUnidad2(),
                f.getUnidad3(),
                f.getUnidad4(),
                f.getUnidad5(),
                f.getUnidad6(),
                f.getAsistenciaPorcentaje()
        );
    }

    public ImportacionResponse toResponse(ImportacionRegistro reg) {
        return new ImportacionResponse(
                reg.getIdImportacion(),
                reg.getIdUsuario(),
                reg.getIdMateriaGrupo(),
                reg.getNombreArchivo(),
                reg.getFormatoArchivo(),
                reg.getEstadoImportacion(),
                reg.getRegistrosProcesados(),
                reg.getFechaImportacion()
        );
    }

    public PreviewImportacionResponse toPreviewResponse(PreviewImportacion p) {
        List<FilaImportacionRequest> filasDto = p.getFilas().stream()
                .map(this::toFilaRequest)
                .toList();

        return new PreviewImportacionResponse(
                p.getNombreArchivo(),
                p.getFormatoArchivo(),
                p.getColumnasDetectadas(),
                p.getTotalFilasValidas(),
                p.getAdvertencias(),
                filasDto
        );
    }
}
