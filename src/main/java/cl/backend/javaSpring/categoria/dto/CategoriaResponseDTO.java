package cl.backend.javaSpring.categoria.dto;

public record CategoriaResponseDTO(
        Long id,
        String nombre,
        String descripcion) {
}