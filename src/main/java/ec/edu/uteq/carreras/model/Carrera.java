package ec.edu.uteq.carreras.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad que representa una carrera universitaria.
 * Se mapea a la tabla "carreras" de H2.
 */
@Entity
@Table(name = "carreras")
public class Carrera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Atributo único. */
    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String facultad;

    /** PRESENCIAL, EN_LINEA o HIBRIDA. */
    @Column(nullable = false, length = 20)
    private String modalidad;

    @Column(name = "duracion_semestres", nullable = false)
    private Integer duracionSemestres;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    @Column(name = "costo_matricula", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoMatricula;

    /** Campo de estado: true = activa, false = inactiva. */
    @Column(nullable = false)
    private boolean estado = true;

    public Carrera() {}

    public Long getId() { return id; }

    public String getNombre() { return nombre; }
    public void setNombre(String v) { nombre = v; }

    public String getFacultad() { return facultad; }
    public void setFacultad(String v) { facultad = v; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String v) { modalidad = v; }

    public Integer getDuracionSemestres() { return duracionSemestres; }
    public void setDuracionSemestres(Integer v) { duracionSemestres = v; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate v) { fechaCreacion = v; }

    public BigDecimal getCostoMatricula() { return costoMatricula; }
    public void setCostoMatricula(BigDecimal v) { costoMatricula = v; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean v) { estado = v; }
}
