package pe.edu.utp.chipzone.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pe.edu.utp.chipzone.exception.CorreoYaRegistradoException;
import pe.edu.utp.chipzone.exception.RegistroInvalidoException;

/** Errores de /api/v1/auth en application/problem+json, con el mismo formato que la API de productos. */
@RestControllerAdvice(assignableTypes = AuthController.class)
public class AuthApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> validacion(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errores = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.computeIfAbsent(error.getField(), k -> new java.util.ArrayList<>())
                .add(error.getDefaultMessage());
        }
        return problema(HttpStatus.BAD_REQUEST, "La solicitud tiene campos invalidos", errores);
    }

    @ExceptionHandler(RegistroInvalidoException.class)
    public ResponseEntity<ProblemDetail> registroInvalido(RegistroInvalidoException ex) {
        return problema(HttpStatus.BAD_REQUEST, "La solicitud tiene campos invalidos",
            Map.of(ex.getCampo(), List.of(ex.getMessage())));
    }

    @ExceptionHandler(CorreoYaRegistradoException.class)
    public ResponseEntity<ProblemDetail> correoDuplicado(CorreoYaRegistradoException ex) {
        return problema(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> cuerpoIlegible(HttpMessageNotReadableException ex) {
        return problema(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es JSON valido", null);
    }

    private ResponseEntity<ProblemDetail> problema(HttpStatus status, String detalle,
            Map<String, List<String>> errores) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detalle);
        if (errores != null) {
            body.setProperty("errors", errores);
        }
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(body);
    }
}
