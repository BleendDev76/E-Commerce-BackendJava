package cl.backend.javaSpring.boleta.exception;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import cl.backend.javaSpring.boleta.controller.BoletaController;
import cl.backend.javaSpring.producto.exception.ProductoNotFoundException;
import cl.backend.javaSpring.usuario.exception.UsuarioNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice(assignableTypes = { BoletaController.class })
public class BoletaExceptionHandler {

    @ExceptionHandler({ BoletaNotFoundException.class, UsuarioNotFoundException.class,
            ProductoNotFoundException.class })
    public ProblemDetail handleNotFound(RuntimeException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Recurso no encontrado");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/recurso-no-encontrado"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler({ StockInsuficienteException.class, EstadoBoletaInvalidoException.class })
    public ProblemDetail handleConflict(RuntimeException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Conflicto al procesar la boleta");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/conflicto-boleta"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos de boleta invalidos");
        problem.setTitle("Error de validacion de boleta");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/validacion-boleta"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        Map<String, String> invalidFields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> invalidFields.put(error.getField(), error.getDefaultMessage()));
        problem.setProperty("invalidParams", invalidFields);
        return problem;
    }
}