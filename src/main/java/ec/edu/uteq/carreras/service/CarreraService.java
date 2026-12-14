package ec.edu.uteq.carreras.service;

import ec.edu.uteq.carreras.component.GeneradorCodigo;
import ec.edu.uteq.carreras.dto.CarreraDTO;
import ec.edu.uteq.carreras.dto.CarreraPatchRequest;
import ec.edu.uteq.carreras.dto.CarreraRequest;
import ec.edu.uteq.carreras.error.CarreraActivaException;
import ec.edu.uteq.carreras.error.CarreraNoEncontradaException;
import ec.edu.uteq.carreras.error.NombreDuplicadoException;
import ec.edu.uteq.carreras.error.ReglaNegocioException;
import ec.edu.uteq.carreras.model.Carrera;
import ec.edu.uteq.carreras.repository.CarreraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class CarreraService {

    private static final Set<String> MODALIDADES = Set.of("PRESENCIAL", "EN_LINEA", "HIBRIDA");

    private final CarreraRepository repository;
    private final GeneradorCodigo generador;

    // Inyección de dependencias por constructor
    public CarreraService(CarreraRepository repository, GeneradorCodigo generador) {
        this.repository = repository;
        this.generador = generador;
    }

    // ---------- Consultas ----------

    public List<CarreraDTO> listar() {
        return repository.findAll().stream().map(this::dto).toList();
    }

    public CarreraDTO buscar(Long id) {
        return dto(obtener(id));
    }

    public List<CarreraDTO> activos() {
        return repository.findByEstadoTrue().stream().map(this::dto).toList();
    }

    public long total() {
        return repository.count();
    }

    /** Búsqueda por un atributo: nombre que contenga el valor (sin distinguir mayúsculas). */
    public List<CarreraDTO> buscarPorNombre(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El parámetro 'valor' no puede estar vacío");
        }
        return repository.findByNombreContainingIgnoreCase(valor.trim())
            .stream().map(this::dto).toList();
    }

    /** Filtro por otro atributo: modalidad (PRESENCIAL, EN_LINEA o HIBRIDA). */
    public List<CarreraDTO> filtrarPorModalidad(String criterio) {
        String modalidad = criterio == null ? "" : criterio.trim().toUpperCase();
        if (!MODALIDADES.contains(modalidad)) {
            throw new ReglaNegocioException("El criterio debe ser PRESENCIAL, EN_LINEA o HIBRIDA");
        }
        return repository.findByModalidadIgnoreCase(modalidad)
            .stream().map(this::dto).toList();
    }

    // ---------- Escritura ----------

    public CarreraDTO crear(CarreraRequest req) {
        validarFecha(req.fechaCreacion());                                   // RN3
        String nombre = req.nombre().trim();
        if (repository.existsByNombreIgnoreCase(nombre)) {                   // RN1
            throw new NombreDuplicadoException(nombre);
        }
        Carrera c = new Carrera();
        copiar(c, req);
        c.setEstado(req.estado() == null || req.estado());
        return dto(repository.save(c));
    }

    /** PUT: reemplaza todos los atributos con el cuerpo completo. */
    public CarreraDTO actualizar(Long id, CarreraRequest req) {
        Carrera c = obtener(id);
        validarFecha(req.fechaCreacion());                                   // RN3
        String nombre = req.nombre().trim();
        if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {       // RN1
            throw new NombreDuplicadoException(nombre);
        }
        copiar(c, req);
        if (req.estado() != null) c.setEstado(req.estado());
        return dto(repository.save(c));
    }

    /** PATCH: modifica únicamente los atributos enviados y conserva el resto. */
    public CarreraDTO parchear(Long id, CarreraPatchRequest p) {
        Carrera c = obtener(id);
        if (p.vacio()) {
            throw new ReglaNegocioException("Debe enviar al menos un atributo para actualizar");
        }
        if (p.nombre() != null) {
            String nombre = p.nombre().trim();
            if (repository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {   // RN1
                throw new NombreDuplicadoException(nombre);
            }
            c.setNombre(nombre);
        }
        if (p.facultad() != null) c.setFacultad(p.facultad().trim());
        if (p.modalidad() != null) c.setModalidad(p.modalidad().trim().toUpperCase());
        if (p.duracionSemestres() != null) c.setDuracionSemestres(p.duracionSemestres());
        if (p.fechaCreacion() != null) {
            validarFecha(p.fechaCreacion());                                 // RN3
            c.setFechaCreacion(p.fechaCreacion());
        }
        if (p.costoMatricula() != null) c.setCostoMatricula(p.costoMatricula());
        if (p.estado() != null) c.setEstado(p.estado());
        return dto(repository.save(c));
    }

    public void eliminar(Long id) {
        Carrera c = obtener(id);
        if (c.isEstado()) {                                                  // RN2
            throw new CarreraActivaException();
        }
        repository.delete(c);
    }

    // ---------- Métodos privados ----------

    private Carrera obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new CarreraNoEncontradaException(id));
    }

    /** RN3: la fecha de creación no puede ser posterior a la fecha actual. */
    private void validarFecha(LocalDate fecha) {
        if (fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La fecha de creación no puede ser posterior a la fecha actual");
        }
    }

    private void copiar(Carrera c, CarreraRequest r) {
        c.setNombre(r.nombre().trim());
        c.setFacultad(r.facultad().trim());
        c.setModalidad(r.modalidad().trim().toUpperCase());
        c.setDuracionSemestres(r.duracionSemestres());
        c.setFechaCreacion(r.fechaCreacion());
        c.setCostoMatricula(r.costoMatricula());
    }

    private CarreraDTO dto(Carrera c) {
        return new CarreraDTO(c.getId(), generador.generar(c.getId()), c.getNombre(),
            c.getFacultad(), c.getModalidad(), c.getDuracionSemestres(),
            c.getFechaCreacion(), c.getCostoMatricula(), c.isEstado());
    }
}
