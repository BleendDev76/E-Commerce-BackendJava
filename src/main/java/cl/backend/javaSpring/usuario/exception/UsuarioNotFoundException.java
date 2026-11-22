
package cl.backend.javaSpring.usuario.exception;

import java.util.UUID;

public class UsuarioNotFoundException extends RuntimeException {

    public UsuarioNotFoundException(UUID id) {
        super("No se encontró el usuario con ID: " + id);
    }

    public UsuarioNotFoundException(String email) {
        super("No se encontró el usuario con email: " + email);
    }
}
