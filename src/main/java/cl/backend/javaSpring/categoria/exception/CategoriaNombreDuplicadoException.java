package cl.backend.javaSpring.categoria.exception;

public class CategoriaNombreDuplicadoException extends RuntimeException {
    public CategoriaNombreDuplicadoException(String nombre) {
        super("Ya existe una categoria registrada con el nombre: " + nombre);
    }
}
