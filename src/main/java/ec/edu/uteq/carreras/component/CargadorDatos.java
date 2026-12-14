package ec.edu.uteq.carreras.component;

import ec.edu.uteq.carreras.model.Carrera;
import ec.edu.uteq.carreras.repository.CarreraRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Inserta 10 carreras ficticias al iniciar la aplicación (app.datos-iniciales=true). */
@Component
@ConditionalOnProperty(name = "app.datos-iniciales", havingValue = "true")
public class CargadorDatos implements CommandLineRunner {

    private final CarreraRepository repository;

    public CargadorDatos(CarreraRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
            carrera("Sistemas de Información", "Facultad de Ciencias de la Computación", "EN_LINEA", 8, "2016-03-15", "180.00", true),
            carrera("Ingeniería de Software", "Facultad de Ciencias de la Computación", "PRESENCIAL", 9, "2012-09-01", "250.00", true),
            carrera("Tecnologías de la Información", "Facultad de Ciencias de la Computación", "HIBRIDA", 8, "2018-04-10", "210.00", true),
            carrera("Ingeniería Agronómica", "Facultad de Ciencias Agrarias", "PRESENCIAL", 10, "2005-02-20", "150.00", true),
            carrera("Medicina Veterinaria", "Facultad de Ciencias Pecuarias", "PRESENCIAL", 10, "2008-10-05", "300.00", true),
            carrera("Administración de Empresas", "Facultad de Ciencias Empresariales", "EN_LINEA", 8, "2014-06-18", "170.00", true),
            carrera("Contabilidad y Auditoría", "Facultad de Ciencias Empresariales", "HIBRIDA", 8, "2010-01-25", "175.00", true),
            carrera("Ingeniería Forestal", "Facultad de Ciencias Ambientales", "PRESENCIAL", 10, "2009-08-12", "160.00", true),
            carrera("Turismo", "Facultad de Ciencias Empresariales", "EN_LINEA", 8, "2019-11-30", "140.00", false),
            carrera("Enfermería", "Facultad de Ciencias de la Salud", "PRESENCIAL", 8, "2020-05-08", "320.00", false)
        ));
    }

    private Carrera carrera(String nombre, String facultad, String modalidad, int semestres,
                            String fecha, String costo, boolean estado) {
        Carrera c = new Carrera();
        c.setNombre(nombre);
        c.setFacultad(facultad);
        c.setModalidad(modalidad);
        c.setDuracionSemestres(semestres);
        c.setFechaCreacion(LocalDate.parse(fecha));
        c.setCostoMatricula(new BigDecimal(costo));
        c.setEstado(estado);
        return c;
    }
}
