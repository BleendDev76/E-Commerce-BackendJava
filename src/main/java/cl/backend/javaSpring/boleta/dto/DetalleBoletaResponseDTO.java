package cl.backend.javaSpring.boleta.dto;

public record DetalleBoletaResponseDTO(

        Long id,
        Long productoId,
        String productoCodigo,
        String productoNombre,
        Integer cantidad,
        Double precioUnitario,
        Double subtotal) {
}