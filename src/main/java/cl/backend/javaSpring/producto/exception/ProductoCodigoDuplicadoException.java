package cl.backend.javaSpring.producto.exception;

public class ProductoCodigoDuplicadoException extends RuntimeException {
    public ProductoCodigoDuplicadoException(String codigo) {
        super("Ya existe un producto registrado con el codigo: " + codigo);
    }
}
