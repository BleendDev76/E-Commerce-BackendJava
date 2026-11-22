package cl.backend.javaSpring.boleta.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import cl.backend.javaSpring.boleta.model.EstadoBoletaEnum;

public record BoletaResponseDTO(
        UUID id,
        UUID usuarioId,
        String usuarioNombre,
        OffsetDateTime fechaEmision,
        Double total,
        EstadoBoletaEnum estado,
        List<DetalleBoletaResponseDTO> detalles) {
}