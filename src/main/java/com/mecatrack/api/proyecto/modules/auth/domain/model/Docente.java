package com.mecatrack.api.proyecto.modules.auth.domain.model;

public class Docente {
    private Integer idUsuario;
    private String nombreCompleto;
    private String correoAcademico;
    private String passwordHash;
    private String departamento;
    private String rol;
    private boolean cuentaVerificada;

    public Docente(
            Integer idUsuario,
            String nombreCompleto,
            String correoAcademico,
            String passwordHash,
            String departamento,
            String rol,
            boolean cuentaVerificada
    ) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.correoAcademico = correoAcademico;
        this.passwordHash = passwordHash;
        this.departamento = departamento;
        this.rol = rol;
        this.cuentaVerificada = cuentaVerificada;
    }

    public Integer getIdUsuario() { return idUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getCorreoAcademico() { return correoAcademico; }
    public String getPasswordHash() { return passwordHash; }
    public String getDepartamento() { return departamento; }
    public String getRol() { return rol; }
    public boolean isCuentaVerificada() { return cuentaVerificada; }
}