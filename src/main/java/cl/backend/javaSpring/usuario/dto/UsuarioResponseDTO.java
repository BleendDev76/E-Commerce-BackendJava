
package cl.backend.javaSpring.usuario.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;

import lombok.Data;

@Data
public class UsuarioResponseDTO {

    private UUID id;

    private String rut;

    private String nombre;

    private String apellidos;

    private String email;

    private LocalDate fechaNacimiento;

    private String region;

    private String comuna;

    private String direccion;

    private RolUsuarioEnum rol;

    private OffsetDateTime createdAt;

}
