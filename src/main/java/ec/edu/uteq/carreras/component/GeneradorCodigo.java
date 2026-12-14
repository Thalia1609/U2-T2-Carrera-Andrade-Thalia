package ec.edu.uteq.carreras.component;

import org.springframework.stereotype.Component;

/** Genera el código de carrera (CAR-0001) a partir del ID; no se almacena en la base. */
@Component
public class GeneradorCodigo {

    public String generar(Long id) {
        return String.format("CAR-%04d", id);
    }
}
