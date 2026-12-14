package ec.edu.uteq.carreras.controller;

import ec.edu.uteq.carreras.dto.CarreraDTO;
import ec.edu.uteq.carreras.dto.CarreraPatchRequest;
import ec.edu.uteq.carreras.dto.CarreraRequest;
import ec.edu.uteq.carreras.service.CarreraService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/carreras")
public class CarreraController {

    private final CarreraService service;

    public CarreraController(CarreraService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarreraDTO> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public CarreraDTO buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<CarreraDTO> crear(@Valid @RequestBody CarreraRequest req) {
        CarreraDTO c = service.crear(req);
        return ResponseEntity.created(URI.create("/api/carreras/" + c.id())).body(c);
    }

    @PutMapping("/{id}")
    public CarreraDTO actualizar(@PathVariable Long id, @Valid @RequestBody CarreraRequest req) {
        return service.actualizar(id, req);
    }

    @PatchMapping("/{id}")
    public CarreraDTO parchear(@PathVariable Long id, @Valid @RequestBody CarreraPatchRequest req) {
        return service.parchear(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/activos")
    public List<CarreraDTO> activos() {
        return service.activos();
    }

    @GetMapping("/total")
    public long total() {
        return service.total();
    }

    // GET /api/carreras/buscar?valor=sistemas  (por nombre)
    @GetMapping("/buscar")
    public List<CarreraDTO> buscarPorNombre(@RequestParam String valor) {
        return service.buscarPorNombre(valor);
    }

    // GET /api/carreras/filtrar?criterio=EN_LINEA  (por modalidad)
    @GetMapping("/filtrar")
    public List<CarreraDTO> filtrar(@RequestParam String criterio) {
        return service.filtrarPorModalidad(criterio);
    }
}
