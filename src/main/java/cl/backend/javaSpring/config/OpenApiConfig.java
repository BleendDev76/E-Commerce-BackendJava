package cl.backend.javaSpring.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

        @Value("${server.port:8081}")
        private String serverPort;

        @Bean
        public OpenAPI customOpenAPI() {
                final String schemeName = "BearerAuth";
                return new OpenAPI()
                                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                                .components(new Components().addSecuritySchemes(schemeName,
                                                new SecurityScheme()
                                                                .name(schemeName)
                                                                .type(SecurityScheme.Type.HTTP)
                                                                .scheme("bearer")
                                                                .bearerFormat("JWT")))
                                .info(new Info()
                                                .title("E-Commerce API")
                                                .version("1.0.0")
                                                .description("Documentacion interactiva de la API REST para el sistema de E-Commerce. "
                                                                + "Incluye modulos de gestion de categorias, productos, boletas y usuarios, "
                                                                + "con respuestas de error estandarizadas bajo el formato ProblemDetail (RFC 7807).")
                                                .contact(new Contact()
                                                                .name("Equipo Backend E-Commerce")
                                                                .email("soporte@ecommerce.cl"))
                                                .license(new License()
                                                                .name("Apache 2.0")
                                                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                                .servers(List.of(
                                                new Server()
                                                                .url("http://localhost:" + serverPort)
                                                                .description("Servidor Local de Desarrollo")));
        }
}