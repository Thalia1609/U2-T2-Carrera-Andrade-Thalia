package ec.edu.uteq.carreras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO de salida: contrato JSON que recibe el cliente. */
public record CarreraDTO(
    Long id,
    String codigo,
    String nombre,
    String facultad,
    String modalidad,
    Integer duracionSemestres,
    LocalDate fechaCreacion,
    BigDecimal costoMatricula,
    boolean estado
) {}
