package cl.backend.javaSpring.boleta.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record BoletaRequestDTO(
        @NotNull(message = "El ID del usuario es obligatorio") UUID usuarioId,
        @NotEmpty(message = "La boleta debe incluir al menos un producto") List<@Valid DetalleBoletaRequestDTO> detalles) {
}