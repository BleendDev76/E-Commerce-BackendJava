package cl.backend.javaSpring.categoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDTO(

        @NotBlank(message = "El nombre es obligatorio") @Size(max = 50, message = "El nombre no puede exceder 50 caracteres") String nombre,
        String descripcion) {
}
