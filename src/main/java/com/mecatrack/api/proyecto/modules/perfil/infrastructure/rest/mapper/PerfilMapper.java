package com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.mapper;

import com.mecatrack.api.proyecto.modules.perfil.domain.model.PerfilDocente;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.MateriaCargaResponse;
import com.mecatrack.api.proyecto.modules.perfil.infrastructure.rest.dto.PerfilResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PerfilMapper {

    public PerfilResponse toResponse(PerfilDocente perfil) {
        List<MateriaCargaResponse> cargaDto = perfil.getCargaAcademica().stream()
                .map(m -> new MateriaCargaResponse(
                        m.getIdMateriaGrupo(),
                        m.getNombreMateria(),
                        m.getGrupoSemestre(),
                        m.getTotalAlumnos()
                ))
                .toList();

        return new PerfilResponse(
                perfil.getIdUsuario(),
                perfil.getNombreCompleto(),
                perfil.getCorreoAcademico(),
                perfil.getDepartamento(),
                perfil.getRol(),
                perfil.isCuentaVerificada(),
                perfil.getPeriodoActivo(),
                perfil.getMateriasAsignadas(),
                perfil.getAlumnosAtendidos(),
                perfil.getAlertasAbiertas(),
                cargaDto
        );
    }
}
