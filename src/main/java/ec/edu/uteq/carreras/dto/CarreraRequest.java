package ec.edu.uteq.carreras.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO de entrada para POST y PUT (cuerpo completo). */
public record CarreraRequest(
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 5, max = 100, message = "El nombre debe tener entre 5 y 100 caracteres")
    String nombre,

    @NotBlank(message = "La facultad es obligatoria")
    @Size(max = 100, message = "La facultad no puede superar 100 caracteres")
    String facultad,

    @NotBlank(message = "La modalidad es obligatoria")
    @Pattern(regexp = "(?i)PRESENCIAL|EN_LINEA|HIBRIDA",
             message = "La modalidad debe ser PRESENCIAL, EN_LINEA o HIBRIDA")
    String modalidad,

    @NotNull(message = "La duración en semestres es obligatoria")
    @Min(value = 4, message = "La duración mínima es 4 semestres")
    @Max(value = 12, message = "La duración máxima es 12 semestres")
    Integer duracionSemestres,

    @NotNull(message = "La fecha de creación es obligatoria (AAAA-MM-DD)")
    LocalDate fechaCreacion,

    @NotNull(message = "El costo de matrícula es obligatorio")
    @DecimalMin(value = "0.00", message = "El costo de matrícula no puede ser negativo")
    @Digits(integer = 8, fraction = 2, message = "El costo admite hasta 8 enteros y 2 decimales")
    BigDecimal costoMatricula,

    Boolean estado
) {}
