package cl.backend.javaSpring.producto;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import cl.backend.javaSpring.boleta.model.Boleta;
import cl.backend.javaSpring.boleta.model.DetalleBoleta;
import cl.backend.javaSpring.boleta.model.EstadoBoletaEnum;
import cl.backend.javaSpring.boleta.repository.BoletaRepository;
import cl.backend.javaSpring.categoria.model.Categoria;
import cl.backend.javaSpring.categoria.repository.CategoriaRepository;
import cl.backend.javaSpring.producto.model.Producto;
import cl.backend.javaSpring.producto.repository.ProductoRepository;
import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;
import cl.backend.javaSpring.usuario.model.UsuariosModel;
import cl.backend.javaSpring.usuario.repository.UsuarioRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:producto_delete_test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "supabase.jwt-secret=test-secret-key-at-least-32-bytes-long!"
})
class ProductoDeleteConBoletaTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private BoletaRepository boletaRepository;

    private MockMvc mockMvc;
    private Producto producto;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        Categoria categoria = categoriaRepository.save(
                Categoria.builder().nombre("Bebidas " + UUID.randomUUID()).descripcion("test").build());

        producto = productoRepository.save(Producto.builder()
                .codigo("PROD-" + UUID.randomUUID())
                .nombre("Cafe")
                .precio(2500.0)
                .stock(10)
                .stockCritico(2)
                .categoria(categoria)
                .destacado(false)
                .build());

        UsuariosModel usuario = new UsuariosModel();
        usuario.setId(UUID.randomUUID());
        usuario.setNombre("Ana");
        usuario.setApellidos("Perez");
        usuario.setEmail("ana-" + usuario.getId() + "@test.cl");
        usuario.setRol(RolUsuarioEnum.CLIENTE);
        usuarioRepository.save(usuario);

        Boleta boleta = Boleta.builder()
                .usuario(usuario)
                .estado(EstadoBoletaEnum.EMITIDA)
                .total(2500.0)
                .build();
        boleta.agregarDetalle(DetalleBoleta.builder()
                .producto(producto)
                .cantidad(1)
                .precioUnitario(2500.0)
                .subtotal(2500.0)
                .build());
        boletaRepository.save(boleta);
    }

    @Test
    void eliminarProductoConBoletasDevuelve409() throws Exception {
        mockMvc.perform(delete("/api/productos/" + producto.getId())
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"))))
                .andExpect(status().isConflict());
    }
}
