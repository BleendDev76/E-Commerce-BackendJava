package cl.backend.javaSpring.boleta.exception;

import java.util.UUID;

public class BoletaNotFoundException extends RuntimeException {
    public BoletaNotFoundException(UUID id) {
        super("Boleta no encontrada con el ID: " + id);
    }
}
