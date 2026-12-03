package com.mecatrack.api.proyecto.modules.perfil.domain.model;

import java.util.List;

public class PerfilDocente {
    private Integer idUsuario;
    private String nombreCompleto;
    private String correoAcademico;
    private String departamento;
    private String rol;
    private boolean cuentaVerificada;
    private String periodoActivo;
    private int materiasAsignadas;
    private long alumnosAtendidos;
    private long alertasAbiertas;
    private List<MateriaCarga> cargaAcademica;

    public PerfilDocente(
            Integer idUsuario,
            String nombreCompleto,
            String correoAcademico,
            String departamento,
            String rol,
            boolean cuentaVerificada,
            String periodoActivo,
            int materiasAsignadas,
            long alumnosAtendidos,
            long alertasAbiertas,
            List<MateriaCarga> cargaAcademica
    ) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.correoAcademico = correoAcademico;
        this.departamento = departamento;
        this.rol = rol;
        this.cuentaVerificada = cuentaVerificada;
        this.periodoActivo = periodoActivo;
        this.materiasAsignadas = materiasAsignadas;
        this.alumnosAtendidos = alumnosAtendidos;
        this.alertasAbiertas = alertasAbiertas;
        this.cargaAcademica = cargaAcademica;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getCorreoAcademico() { return correoAcademico; }
    public String getDepartamento() { return departamento; }
    public String getRol() { return rol; }
    public boolean isCuentaVerificada() { return cuentaVerificada; }
    public String getPeriodoActivo() { return periodoActivo; }
    public int getMateriasAsignadas() { return materiasAsignadas; }
    public long getAlumnosAtendidos() { return alumnosAtendidos; }
    public long getAlertasAbiertas() { return alertasAbiertas; }
    public List<MateriaCarga> getCargaAcademica() { return cargaAcademica; }
}