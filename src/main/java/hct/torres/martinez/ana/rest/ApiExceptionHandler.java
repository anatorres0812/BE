
package hct.torres.martinez.ana.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validar(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", "Error de validación",
                "errores", errores
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> errorArgumento(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest().body(Map.of(
                "mensaje", ex.getMessage()
        ));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> errorEstado(
            IllegalStateException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "mensaje", ex.getMessage()
        ));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> errorGeneral(
            RuntimeException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "mensaje", ex.getMessage() == null
                        ? "No se pudo completar la operación"
                        : ex.getMessage()
        ));
    }
}
