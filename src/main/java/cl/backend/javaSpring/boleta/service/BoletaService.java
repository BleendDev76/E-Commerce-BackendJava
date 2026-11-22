package cl.backend.javaSpring.boleta.service;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.javaSpring.boleta.dto.BoletaRequestDTO;
import cl.backend.javaSpring.boleta.dto.BoletaResponseDTO;
import cl.backend.javaSpring.boleta.dto.DetalleBoletaRequestDTO;
import cl.backend.javaSpring.boleta.dto.EstadoBoletaRequestDTO;
import cl.backend.javaSpring.boleta.exception.BoletaNotFoundException;
import cl.backend.javaSpring.boleta.exception.EstadoBoletaInvalidoException;
import cl.backend.javaSpring.boleta.exception.StockInsuficienteException;
import cl.backend.javaSpring.boleta.mapper.BoletaMapper;
import cl.backend.javaSpring.boleta.model.Boleta;
import cl.backend.javaSpring.boleta.model.DetalleBoleta;
import cl.backend.javaSpring.boleta.model.EstadoBoletaEnum;
import cl.backend.javaSpring.boleta.repository.BoletaRepository;
import cl.backend.javaSpring.producto.exception.ProductoNotFoundException;
import cl.backend.javaSpring.producto.model.Producto;
import cl.backend.javaSpring.producto.repository.ProductoRepository;
import cl.backend.javaSpring.usuario.exception.UsuarioNotFoundException;
import cl.backend.javaSpring.usuario.model.UsuariosModel;
import cl.backend.javaSpring.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;
    private final BoletaMapper boletaMapper;

    @Transactional(readOnly = true)
    public List<BoletaResponseDTO> obtenerTodas() {
        return boletaRepository.findAll(Sort.by(Sort.Direction.DESC, "fechaEmision"))
                .stream()
                .map(boletaMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public BoletaResponseDTO obtenerPorId(UUID id) {
        return boletaRepository.findById(id)
                .map(boletaMapper::toDTO)
                .orElseThrow(() -> new BoletaNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponseDTO> obtenerPorUsuario(UUID usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new UsuarioNotFoundException(usuarioId);
        }
        return boletaRepository.findByUsuarioIdOrderByFechaEmisionDesc(usuarioId)
                .stream()
                .map(boletaMapper::toDTO)
                .toList();
    }

    public BoletaResponseDTO crear(BoletaRequestDTO dto) {
        UsuariosModel usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new UsuarioNotFoundException(dto.usuarioId()));

        Boleta boleta = Boleta.builder()
                .usuario(usuario)
                .estado(EstadoBoletaEnum.EMITIDA)
                .total(0.0)
                .build();

        double total = 0.0;
        for (DetalleBoletaRequestDTO item : dto.detalles()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ProductoNotFoundException(item.productoId()));

            if (producto.getStock() < item.cantidad()) {
                throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), item.cantidad());
            }

            producto.setStock(producto.getStock() - item.cantidad());

            double precioUnitario = producto.getPrecio();
            double subtotal = precioUnitario * item.cantidad();
            total += subtotal;

            boleta.agregarDetalle(DetalleBoleta.builder()
                    .producto(producto)
                    .cantidad(item.cantidad())
                    .precioUnitario(precioUnitario)
                    .subtotal(subtotal)
                    .build());
        }

        boleta.setTotal(total);
        return boletaMapper.toDTO(boletaRepository.save(boleta));
    }

    public BoletaResponseDTO cambiarEstado(UUID id, EstadoBoletaRequestDTO dto) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new BoletaNotFoundException(id));

        EstadoBoletaEnum actual = boleta.getEstado();
        EstadoBoletaEnum nuevo = dto.estado();

        if (actual == nuevo) {
            return boletaMapper.toDTO(boleta);
        }
        if (actual == EstadoBoletaEnum.ANULADA) {
            throw new EstadoBoletaInvalidoException("No se puede cambiar el estado de una boleta ya anulada");
        }
        if (nuevo == EstadoBoletaEnum.ANULADA) {
            for (DetalleBoleta detalle : boleta.getDetalles()) {
                Producto producto = detalle.getProducto();
                producto.setStock(producto.getStock() + detalle.getCantidad());
            }
        }

        boleta.setEstado(nuevo);
        return boletaMapper.toDTO(boletaRepository.save(boleta));
    }
}