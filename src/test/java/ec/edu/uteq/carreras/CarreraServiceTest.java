package ec.edu.uteq.carreras;

import ec.edu.uteq.carreras.component.GeneradorCodigo;
import ec.edu.uteq.carreras.dto.CarreraDTO;
import ec.edu.uteq.carreras.dto.CarreraPatchRequest;
import ec.edu.uteq.carreras.dto.CarreraRequest;
import ec.edu.uteq.carreras.error.CarreraActivaException;
import ec.edu.uteq.carreras.error.NombreDuplicadoException;
import ec.edu.uteq.carreras.error.ReglaNegocioException;
import ec.edu.uteq.carreras.model.Carrera;
import ec.edu.uteq.carreras.repository.CarreraRepository;
import ec.edu.uteq.carreras.service.CarreraService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de las reglas de negocio (sin levantar Spring). */
class CarreraServiceTest {

    private CarreraRepository repository;
    private CarreraService service;

    @BeforeEach
    void preparar() {
        repository = Mockito.mock(CarreraRepository.class);
        service = new CarreraService(repository, new GeneradorCodigo());
    }

    private CarreraRequest request(String nombre, LocalDate fecha) {
        return new CarreraRequest(nombre, "Facultad de Pruebas", "PRESENCIAL", 8,
            fecha, new BigDecimal("100.00"), null);
    }

    private Carrera carrera(boolean estado) {
        Carrera c = new Carrera();
        c.setNombre("Carrera de Prueba");
        c.setFacultad("Facultad de Pruebas");
        c.setModalidad("PRESENCIAL");
        c.setDuracionSemestres(8);
        c.setFechaCreacion(LocalDate.of(2020, 1, 1));
        c.setCostoMatricula(new BigDecimal("100.00"));
        c.setEstado(estado);
        return c;
    }

    @Test
    void nombreDuplicadoLanzaConflicto() {
        when(repository.existsByNombreIgnoreCase("Carrera Repetida")).thenReturn(true);
        assertThrows(NombreDuplicadoException.class,
            () -> service.crear(request("Carrera Repetida", LocalDate.of(2020, 1, 1))));
    }

    @Test
    void fechaFuturaViolaReglaDeNegocio() {
        assertThrows(ReglaNegocioException.class,
            () -> service.crear(request("Carrera Nueva", LocalDate.now().plusDays(1))));
    }

    @Test
    void noSePuedeEliminarCarreraActiva() {
        when(repository.findById(1L)).thenReturn(Optional.of(carrera(true)));
        assertThrows(CarreraActivaException.class, () -> service.eliminar(1L));
    }

    @Test
    void patchModificaSoloLosAtributosEnviados() {
        when(repository.findById(1L)).thenReturn(Optional.of(carrera(true)));
        when(repository.save(any(Carrera.class))).thenAnswer(inv -> inv.getArgument(0));

        CarreraPatchRequest patch = new CarreraPatchRequest(
            null, null, null, null, null, new BigDecimal("99.00"), null);
        CarreraDTO resultado = service.parchear(1L, patch);

        assertEquals(0, new BigDecimal("99.00").compareTo(resultado.costoMatricula()));
        assertEquals("Carrera de Prueba", resultado.nombre());
        assertEquals(8, resultado.duracionSemestres());
        assertTrue(resultado.estado());
    }
}
