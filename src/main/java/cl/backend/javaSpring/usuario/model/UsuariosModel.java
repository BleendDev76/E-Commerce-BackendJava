
package cl.backend.javaSpring.usuario.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import cl.backend.javaSpring.usuario.mapper.RolUsuarioConverter;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "usuarios")
public class UsuariosModel {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "rut")
    private String rut;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "apellidos")
    private String apellidos;

    @Column(name = "email")
    private String email;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "region")
    private String region;

    @Column(name = "comuna")
    private String comuna;

    @Column(name = "direccion")
    private String direccion;

    @Convert(converter = RolUsuarioConverter.class)
    @Column(name = "rol", length = 30)
    private RolUsuarioEnum rol;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}


