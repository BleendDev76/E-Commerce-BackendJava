package cl.backend.javaSpring.boleta;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import cl.backend.javaSpring.boleta.dto.BoletaRequestDTO;
import cl.backend.javaSpring.boleta.dto.DetalleBoletaRequestDTO;
import cl.backend.javaSpring.boleta.dto.EstadoBoletaRequestDTO;
import cl.backend.javaSpring.boleta.exception.StockInsuficienteException;
import cl.backend.javaSpring.boleta.mapper.BoletaMapper;
import cl.backend.javaSpring.boleta.model.Boleta;
import cl.backend.javaSpring.boleta.model.DetalleBoleta;
import cl.backend.javaSpring.boleta.model.EstadoBoletaEnum;
import cl.backend.javaSpring.boleta.repository.BoletaRepository;
import cl.backend.javaSpring.boleta.service.BoletaService;
import cl.backend.javaSpring.producto.model.Producto;
import cl.backend.javaSpring.producto.repository.ProductoRepository;
import cl.backend.javaSpring.usuario.model.UsuariosModel;
import cl.backend.javaSpring.usuario.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock
    private BoletaRepository boletaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ProductoRepository productoRepository;
    @Spy
    private BoletaMapper boletaMapper;

    @InjectMocks
    private BoletaService boletaService;

    @Test
    void crearDescuentaStockYAnularLoRepone() {
        UUID userId = UUID.randomUUID();
        UsuariosModel usuario = new UsuariosModel();
        usuario.setId(userId);
        usuario.setNombre("Ana");
        usuario.setApellidos("Perez");

        Producto cafe = Producto.builder().id(1L).codigo("CAF-1").nombre("Cafe").precio(2500.0).stock(10).build();

        when(usuarioRepository.findById(userId)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(cafe));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        var creada = boletaService.crear(new BoletaRequestDTO(userId, List.of(new DetalleBoletaRequestDTO(1L, 3))));

        assertEquals(7500.0, creada.total());
        assertEquals(7, cafe.getStock());

        Boleta entidad = Boleta.builder()
                .id(UUID.randomUUID())
                .usuario(usuario)
                .estado(EstadoBoletaEnum.EMITIDA)
                .total(7500.0)
                .build();
        entidad.agregarDetalle(
                DetalleBoleta.builder().producto(cafe).cantidad(3).precioUnitario(2500.0).subtotal(7500.0).build());

        when(boletaRepository.findById(entidad.getId())).thenReturn(Optional.of(entidad));

        boletaService.cambiarEstado(entidad.getId(), new EstadoBoletaRequestDTO(EstadoBoletaEnum.ANULADA));
        assertEquals(10, cafe.getStock());
    }

    @Test
    void crearFallaSiStockEsInsuficiente() {
        UUID userId = UUID.randomUUID();
        UsuariosModel usuario = new UsuariosModel();
        usuario.setId(userId);
        Producto cafe = Producto.builder().id(1L).nombre("Cafe").precio(2500.0).stock(2).build();

        when(usuarioRepository.findById(userId)).thenReturn(Optional.of(usuario));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(cafe));

        assertThrows(StockInsuficienteException.class,
                () -> boletaService.crear(new BoletaRequestDTO(userId, List.of(new DetalleBoletaRequestDTO(1L, 5)))));
    }
}