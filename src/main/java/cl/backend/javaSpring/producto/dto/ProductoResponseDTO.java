package cl.backend.javaSpring.producto.dto;

import cl.backend.javaSpring.categoria.dto.CategoriaResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

@Schema(description = "Datos de respuesta con el detalle de un producto")
public record ProductoResponseDTO(
                @Schema(description = "ID unico autogenerado del producto", example = "1") Long id,

                @Schema(description = "Codigo unico del producto", example = "PROD-001") String codigo,

                @Schema(description = "Nombre comercial del producto", example = "Cafe Americano 250ml") String nombre,

                @Schema(description = "Descripcion del producto", example = "Cafe espresso doble con agua caliente.") String descripcion,

                @Schema(description = "Precio unitario del producto", example = "2500.0") Double precio,

                @Schema(description = "Stock actual disponible", example = "50") Integer stock,

                @Schema(description = "Stock critico configurado", example = "5") Integer stockCritico,

                @Schema(description = "Categoria asociada al producto") CategoriaResponseDTO categoria,

                @Schema(description = "URL de la imagen del producto", example = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd") String imagenUrl,

                @Schema(description = "Fecha y hora de creacion del producto en formato ISO-8601", example = "2026-11-12T15:30:00Z") OffsetDateTime createdAt,

                @Schema(description = "Indica si el producto esta marcado como destacado", example = "true") Boolean destacado) {
}