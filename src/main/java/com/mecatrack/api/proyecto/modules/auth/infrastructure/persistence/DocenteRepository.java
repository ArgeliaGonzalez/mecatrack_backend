package com.mecatrack.api.proyecto.modules.auth.infrastructure.persistence;

import com.mecatrack.api.proyecto.modules.auth.domain.model.Docente;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Entity
@Table(name = "Usuarios")
class UsuarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdUsuario")
    Integer idUsuario;

    @Column(name = "NombreCompleto", nullable = false, length = 150)
    String nombreCompleto;

    @Column(name = "CorreoAcademico", nullable = false, unique = true, length = 150)
    String correoAcademico;

    @Column(name = "PasswordHash", nullable = false, length = 255)
    String passwordHash;

    @Column(name = "Departamento", length = 150)
    String departamento;

    @Column(name = "Rol", nullable = false, length = 50)
    String rol;

    @Column(name = "CuentaVerificada", nullable = false)
    Boolean cuentaVerificada = true;

    @Column(name = "FechaCreacion", nullable = false)
    LocalDateTime fechaCreacion = LocalDateTime.now();

    Docente toDomain() {
        return new Docente(
                idUsuario, nombreCompleto, correoAcademico,
                passwordHash, departamento, rol, Boolean.TRUE.equals(cuentaVerificada)
        );
    }

    static UsuarioEntity fromDomain(Docente d) {
        UsuarioEntity e = new UsuarioEntity();
        e.idUsuario = d.getIdUsuario();
        e.nombreCompleto = d.getNombreCompleto();
        e.correoAcademico = d.getCorreoAcademico();
        e.passwordHash = d.getPasswordHash();
        e.departamento = d.getDepartamento();
        e.rol = d.getRol();
        e.cuentaVerificada = d.isCuentaVerificada();
        return e;
    }
}

interface SpringUsuarioJpa extends JpaRepository<UsuarioEntity, Integer> {
    Optional<UsuarioEntity> findByCorreoAcademico(String correoAcademico);
    boolean existsByCorreoAcademico(String correoAcademico);
}

@Repository
public class DocenteRepository {

    private final SpringUsuarioJpa jpa;

    public DocenteRepository(SpringUsuarioJpa jpa) {
        this.jpa = jpa;
    }

    public Optional<Docente> findByCorreo(String correo) {
        return jpa.findByCorreoAcademico(correo).map(UsuarioEntity::toDomain);
    }

    public boolean existsByCorreo(String correo) {
        return jpa.existsByCorreoAcademico(correo);
    }

    public Docente save(Docente docente) {
        return jpa.save(UsuarioEntity.fromDomain(docente)).toDomain();
    }
}