package cl.backend.javaSpring.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import cl.backend.javaSpring.usuario.model.RolUsuarioEnum;
import cl.backend.javaSpring.usuario.model.UsuariosModel;
import cl.backend.javaSpring.usuario.repository.UsuarioRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sec_test",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "supabase.jwt-secret=test-secret-key-at-least-32-bytes-long!"
})
class SecurityConfigTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    void catalogoEsPublicoYBoletasExigeToken() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(post("/api/boletas")).andExpect(status().isUnauthorized());
    }

    @Test
    void listarUsuariosSoloPermiteAdministrador() throws Exception {
        mockMvc.perform(get("/api/usuarios")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/usuarios")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"))))
                .andExpect(status().isOk());
    }

    @Test
    void clienteSoloAccedeASuPropioPerfilYBoletas() throws Exception {
        UUID duenoId = UUID.randomUUID();
        UUID otroId = UUID.randomUUID();

        UsuariosModel usuario = new UsuariosModel();
        usuario.setId(duenoId);
        usuario.setNombre("Camila");
        usuario.setApellidos("Soto");
        usuario.setEmail("camila@test.cl");
        usuario.setRol(RolUsuarioEnum.CLIENTE);
        usuarioRepository.save(usuario);

        mockMvc.perform(get("/api/usuarios/" + otroId)
                .with(jwt().jwt(j -> j.subject(duenoId.toString()))
                        .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/usuarios/" + duenoId)
                .with(jwt().jwt(j -> j.subject(duenoId.toString()))
                        .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/boletas/usuario/" + otroId)
                .with(jwt().jwt(j -> j.subject(duenoId.toString()))
                        .authorities(new SimpleGrantedAuthority("ROLE_CLIENTE"))))
                .andExpect(status().isForbidden());
    }
}