package ec.edu.uteq.carreras.error;

/** Regla de negocio 2: una carrera activa no se puede eliminar (HTTP 409). */
public class CarreraActivaException extends RuntimeException {
    public CarreraActivaException() {
        super("No se puede eliminar una carrera activa; inactívela primero (estado=false)");
    }
}
