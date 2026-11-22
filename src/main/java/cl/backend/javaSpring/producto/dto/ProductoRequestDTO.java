package cl.backend.javaSpring.producto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Estructura de datos para la creacion o actualizacion de un producto")
public record ProductoRequestDTO(
        @Schema(description = "Codigo unico identificador del producto", example = "PROD-001", minLength = 3, maxLength = 50) @NotBlank(message = "El codigo es obligatorio") @Size(min = 3, max = 50, message = "El codigo debe tener entre 3 y 50 caracteres") String codigo,

        @Schema(description = "Nombre comercial del producto", example = "Cafe Americano 250ml", maxLength = 100) @NotBlank(message = "El nombre es obligatorio") @Size(max = 100, message = "El nombre no puede exceder 100 caracteres") String nombre,

        @Schema(description = "Descripcion detallada del producto", example = "Cafe espresso doble con agua caliente.") String descripcion,

        @Schema(description = "Precio unitario del producto", example = "2500.0", minimum = "0.1") @NotNull(message = "El precio es obligatorio") @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0") Double precio,

        @Schema(description = "Cantidad de stock disponible", example = "50", minimum = "0") @NotNull(message = "El stock es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock,

        @Schema(description = "Umbral de stock critico para alertas (por defecto 5)", example = "5", minimum = "0") @Min(value = 0, message = "El stock critico no puede ser negativo") Integer stockCritico,

        @Schema(description = "ID de la categoria del producto", example = "1") @NotNull(message = "La categoria es obligatoria") Long categoriaId,

        @Schema(description = "URL de la imagen del producto", example = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd") String imagenUrl,

        @Schema(description = "Indica si el producto es destacado", example = "true", defaultValue = "false") Boolean destacado) {

    public ProductoRequestDTO {
        if (stockCritico == null)
            stockCritico = 5;
        if (destacado == null)
            destacado = false;
    }
}