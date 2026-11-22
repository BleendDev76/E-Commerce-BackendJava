package cl.backend.javaSpring.boleta.exception;

public class EstadoBoletaInvalidoException extends RuntimeException {
    public EstadoBoletaInvalidoException(String mensaje) {
        super(mensaje);
    }
}