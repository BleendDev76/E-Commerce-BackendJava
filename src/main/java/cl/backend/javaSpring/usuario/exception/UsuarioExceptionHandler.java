package cl.backend.javaSpring.usuario.exception;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import cl.backend.javaSpring.usuario.controller.UsuarioController;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice(assignableTypes = { UsuarioController.class })
public class UsuarioExceptionHandler {

    @ExceptionHandler(UsuarioNotFoundException.class)
    public ProblemDetail handleNotFound(UsuarioNotFoundException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Usuario no encontrado");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/usuario-no-encontrado"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos de usuario invalidos");
        problem.setTitle("Error de validacion de usuario");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/validacion-usuario"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        Map<String, String> invalidFields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> invalidFields.put(error.getField(), error.getDefaultMessage()));
        problem.setProperty("invalidParams", invalidFields);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Formato JSON invalido o rol no reconocido (use ADMINISTRADOR, VENDEDOR o CLIENTE)");
        problem.setTitle("Solicitud de usuario mal formada");
        problem.setType(URI.create("https://api.ecommerce.cl/errors/solicitud-usuario-invalida"));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}