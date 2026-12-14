package ec.edu.uteq.carreras.error;

/** Regla de negocio 1: el nombre de la carrera debe ser único (HTTP 409). */
public class NombreDuplicadoException extends RuntimeException {
    public NombreDuplicadoException(String nombre) {
        super("Ya existe una carrera con el nombre '" + nombre + "'");
    }
}
