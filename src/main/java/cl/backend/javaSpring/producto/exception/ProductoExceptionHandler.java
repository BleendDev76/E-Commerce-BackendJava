package cl.backend.javaSpring.producto.exception;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import cl.backend.javaSpring.categoria.exception.CategoriaNotFoundException;
import cl.backend.javaSpring.producto.controller.ProductoController;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice(assignableTypes = { ProductoController.class })
public class ProductoExceptionHandler {

    @ExceptionHandler(ProductoNotFoundException.class)
    public ProblemDetail handleProductoNotFound(ProductoNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Producto no encontrado");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/producto-no-encontrado"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(ProductoCodigoDuplicadoException.class)
    public ProblemDetail handleCodigoDuplicado(ProductoCodigoDuplicadoException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflicto con codigo de producto");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/codigo-duplicado"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos de producto invalidos");
        problem.setTitle("Error de validacion de producto");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/validacion-producto"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        Map<String, String> invalidFields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> invalidFields.put(error.getField(), error.getDefaultMessage()));
        problem.setProperty("invalidParams", invalidFields);
        return problem;
    }

    @ExceptionHandler(CategoriaNotFoundException.class)
    public ProblemDetail handleCategoriaNotFound(CategoriaNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Categoria no encontrada");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/categoria-no-encontrada"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrityViolation(DataIntegrityViolationException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "No se puede eliminar el producto porque tiene boletas asociadas");
        problem.setTitle("Producto en uso");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/producto-en-uso"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

}
