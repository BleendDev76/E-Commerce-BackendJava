package cl.backend.javaSpring.categoria.exception;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import cl.backend.javaSpring.categoria.controller.CategoriaController;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice(assignableTypes = { CategoriaController.class })
public class CategoriaExceptionHandler {

    @ExceptionHandler(CategoriaNotFoundException.class)
    public ProblemDetail handleNotFound(CategoriaNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Categoria no encontrada");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/categoria-no-encontrada"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(CategoriaNombreDuplicadoException.class)
    public ProblemDetail handleDuplicado(CategoriaNombreDuplicadoException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflicto con nombre de categoria");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/categoria-duplicada"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos de categoria invalidos");
        problem.setTitle("Error de validacion de categoria");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/validacion-categoria"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        Map<String, String> invalidFields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> invalidFields.put(error.getField(), error.getDefaultMessage()));
        problem.setProperty("invalidParams", invalidFields);
        return problem;
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrityViolation(
            org.springframework.dao.DataIntegrityViolationException ex,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "No se puede eliminar la categoria porque tiene productos asociados");
        problem.setTitle("Categoria en uso");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/categoria-en-uso"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

}