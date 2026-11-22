package cl.backend.javaSpring.usuario.dto;

import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;
import jakarta.validation.constraints.NotNull;

public record CambiarRolRequestDTO(
        @NotNull(message = "El rol es obligatorio") RolUsuarioEnum rol) {
}