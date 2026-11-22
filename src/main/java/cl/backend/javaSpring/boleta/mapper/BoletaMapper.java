package cl.backend.javaSpring.boleta.mapper;

import org.springframework.stereotype.Component;

import cl.backend.javaSpring.boleta.dto.BoletaResponseDTO;
import cl.backend.javaSpring.boleta.dto.DetalleBoletaResponseDTO;
import cl.backend.javaSpring.boleta.model.Boleta;
import cl.backend.javaSpring.boleta.model.DetalleBoleta;

@Component
public class BoletaMapper {

    public BoletaResponseDTO toDTO(Boleta boleta) {
        if (boleta == null)
            return null;

        String nombreCompleto = (boleta.getUsuario().getNombre() + " "
                + (boleta.getUsuario().getApellidos() != null ? boleta.getUsuario().getApellidos() : "")).trim();

        return new BoletaResponseDTO(
                boleta.getId(),
                boleta.getUsuario().getId(),
                nombreCompleto,
                boleta.getFechaEmision(),
                boleta.getTotal(),
                boleta.getEstado(),
                boleta.getDetalles().stream().map(this::toDetalleDTO).toList());
    }

    public DetalleBoletaResponseDTO toDetalleDTO(DetalleBoleta detalle) {
        return new DetalleBoletaResponseDTO(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getProducto().getCodigo(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal());
    }
}