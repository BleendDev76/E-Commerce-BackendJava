package cl.backend.javaSpring.boleta.dto;

import cl.backend.javaSpring.boleta.model.EstadoBoletaEnum;
import jakarta.validation.constraints.NotNull;

public record EstadoBoletaRequestDTO(
        @NotNull(message = "El nuevo estado es obligatorio") EstadoBoletaEnum estado) {
}