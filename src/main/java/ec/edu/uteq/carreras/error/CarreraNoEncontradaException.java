package ec.edu.uteq.carreras.error;

/** Se lanza cuando no existe una carrera con el ID solicitado (HTTP 404). */
public class CarreraNoEncontradaException extends RuntimeException {
    public CarreraNoEncontradaException(Long id) {
        super("Carrera no encontrada con id " + id);
    }
}
