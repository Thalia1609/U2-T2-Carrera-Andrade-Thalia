package ec.edu.uteq.carreras.repository;

import ec.edu.uteq.carreras.model.Carrera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarreraRepository extends JpaRepository<Carrera, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    List<Carrera> findByEstadoTrue();

    List<Carrera> findByNombreContainingIgnoreCase(String valor);

    List<Carrera> findByModalidadIgnoreCase(String modalidad);
}
