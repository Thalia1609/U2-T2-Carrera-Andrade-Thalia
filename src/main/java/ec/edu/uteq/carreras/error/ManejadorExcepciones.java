package ec.edu.uteq.carreras.error;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Manejo centralizado de excepciones: el controlador no necesita try/catch. */
@RestControllerAdvice
public class ManejadorExcepciones {

    // 404
    @ExceptionHandler(CarreraNoEncontradaException.class)
    public ResponseEntity<ApiError> noEncontrada(CarreraNoEncontradaException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of());
    }

    // 409
    @ExceptionHandler({NombreDuplicadoException.class, CarreraActivaException.class})
    public ResponseEntity<ApiError> conflicto(RuntimeException ex) {
        return respuesta(HttpStatus.CONFLICT, ex.getMessage(), Map.of());
    }

    // 409 (restricción de base de datos, por ejemplo unique)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> integridad(DataIntegrityViolationException ex) {
        return respuesta(HttpStatus.CONFLICT, "Conflicto de datos: se violó una restricción de la base de datos", Map.of());
    }

    // 400: reglas de negocio de servicio
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiError> reglaNegocio(ReglaNegocioException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, ex.getMessage(), Map.of());
    }

    // 400: Bean Validation (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validacion(MethodArgumentNotValidException ex) {
        Map<String, String> detalles = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
            .forEach(fe -> detalles.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return respuesta(HttpStatus.BAD_REQUEST, "Datos de entrada inválidos", detalles);
    }

    // 400: JSON mal formado, tipos o fechas incorrectas
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> jsonInvalido(HttpMessageNotReadableException ex) {
        return respuesta(HttpStatus.BAD_REQUEST,
            "Cuerpo de la petición inválido (revise el JSON, los tipos y las fechas AAAA-MM-DD)", Map.of());
    }

    // 400: parámetro de ruta o consulta con tipo incorrecto (por ejemplo, id=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> tipoIncorrecto(MethodArgumentTypeMismatchException ex) {
        return respuesta(HttpStatus.BAD_REQUEST,
            "El parámetro '" + ex.getName() + "' tiene un valor inválido", Map.of());
    }

    private ResponseEntity<ApiError> respuesta(HttpStatus status, String mensaje, Map<String, String> detalles) {
        ApiError body = new ApiError(LocalDateTime.now(), status.value(),
            status.getReasonPhrase(), mensaje, detalles);
        return ResponseEntity.status(status).body(body);
    }
}
