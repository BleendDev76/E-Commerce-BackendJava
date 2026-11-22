package cl.backend.javaSpring.categoria.exception;

public class CategoriaNotFoundException extends RuntimeException {
    public CategoriaNotFoundException(Long id) {
        super("Categoria no encontrada con el ID: " + id);
    }
}
