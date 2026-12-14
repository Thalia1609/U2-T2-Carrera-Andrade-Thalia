package ec.edu.uteq.carreras.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de entrada para PATCH. Todos los campos son opcionales: solo se modifican
 * los atributos enviados. Las validaciones se aplican únicamente si el campo viene
 * en la petición (un valor null es válido porque significa "no modificar").
 */
public record CarreraPatchRequest(
    @Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar en blanco")
    @Size(min = 5, max = 100, message = "El nombre debe tener entre 5 y 100 caracteres")
    String nombre,

    @Pattern(regexp = ".*\\S.*", message = "La facultad no puede estar en blanco")
    @Size(max = 100, message = "La facultad no puede superar 100 caracteres")
    String facultad,

    @Pattern(regexp = "(?i)PRESENCIAL|EN_LINEA|HIBRIDA",
             message = "La modalidad debe ser PRESENCIAL, EN_LINEA o HIBRIDA")
    String modalidad,

    @Min(value = 4, message = "La duración mínima es 4 semestres")
    @Max(value = 12, message = "La duración máxima es 12 semestres")
    Integer duracionSemestres,

    LocalDate fechaCreacion,

    @DecimalMin(value = "0.00", message = "El costo de matrícula no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El costo admite hasta 8 enteros y 2 decimales")
    BigDecimal costoMatricula,

    Boolean estado
) {
    /** Indica si la petición no trae ningún atributo para modificar. */
    public boolean vacio() {
        return nombre == null && facultad == null && modalidad == null
            && duracionSemestres == null && fechaCreacion == null
            && costoMatricula == null && estado == null;
    }
}
