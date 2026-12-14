package ec.edu.uteq.carreras.error;

/** Regla de negocio 3 y otras validaciones de servicio (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
