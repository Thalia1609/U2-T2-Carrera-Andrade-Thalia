package ec.edu.uteq.carreras.error;

import java.time.LocalDateTime;
import java.util.Map;

/** Estructura uniforme de las respuestas de error. */
public record ApiError(
    LocalDateTime timestamp,
    int status,
    String error,
    String mensaje,
    Map<String, String> detalles
) {}
