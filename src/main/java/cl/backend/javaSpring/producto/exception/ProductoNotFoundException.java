package cl.backend.javaSpring.producto.exception;

public class ProductoNotFoundException extends RuntimeException {
    public ProductoNotFoundException(Long id) {
        super("Producto no encontrado con el ID: " + id);
    }
}
