package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Método del camino básico (ver docs/camino-basico.md).
 * registrarPrestamo(): V(G) = 5  -> caminos C1..C5
 * devolverLibro():     V(G) = 3  -> caminos D1..D3
 */
class CaminoBasicoTest {

    private EstudianteRepository estudianteRepo;
    private LibroRepository libroRepo;
    private PrestamoRepository prestamoRepo;
    private PrestamoService service;

    @BeforeEach
    void preparar() {
        estudianteRepo = mock(EstudianteRepository.class);
        libroRepo = mock(LibroRepository.class);
        prestamoRepo = mock(PrestamoRepository.class);
        service = new PrestamoService(estudianteRepo, libroRepo, prestamoRepo);
    }

    // ---------- registrarPrestamo ----------

    @Test
    void c1_libroNoExiste() {
        when(libroRepo.findById(1L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.registrarPrestamo(1L, 1L));
    }

    @Test
    void c2_sinEjemplares() {
        when(libroRepo.findById(1L)).thenReturn(Optional.of(new Libro("1", "T", "A", 0)));
        assertThrows(ReglaNegocioException.class, () -> service.registrarPrestamo(1L, 1L));
    }

    @Test
    void c3_estudianteInactivo() {
        when(libroRepo.findById(1L)).thenReturn(Optional.of(new Libro("1", "T", "A", 2)));
        when(estudianteRepo.findById(1L)).thenReturn(Optional.of(new Estudiante("Ana", "1", "INACTIVO")));
        assertThrows(ReglaNegocioException.class, () -> service.registrarPrestamo(1L, 1L));
    }

    @Test
    void c4_tresPrestamosActivos() {
        when(libroRepo.findById(1L)).thenReturn(Optional.of(new Libro("1", "T", "A", 2)));
        when(estudianteRepo.findById(1L)).thenReturn(Optional.of(new Estudiante("Ana", "1", "ACTIVO")));
        when(prestamoRepo.countByEstudianteIdAndEstado(1L, "ACTIVO")).thenReturn(3L);
        assertThrows(ReglaNegocioException.class, () -> service.registrarPrestamo(1L, 1L));
    }

    @Test
    void c5_prestamoExitoso() {
        Libro libro = new Libro("1", "T", "A", 2);
        when(libroRepo.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepo.findById(1L)).thenReturn(Optional.of(new Estudiante("Ana", "1", "ACTIVO")));
        when(prestamoRepo.countByEstudianteIdAndEstado(1L, "ACTIVO")).thenReturn(2L);
        when(prestamoRepo.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));

        Prestamo p = service.registrarPrestamo(1L, 1L);

        assertEquals("ACTIVO", p.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }

    // ---------- devolverLibro ----------

    @Test
    void d1_prestamoNoExiste() {
        when(prestamoRepo.findById(9L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.devolverLibro(9L));
    }

    @Test
    void d2_prestamoYaDevuelto() {
        Prestamo p = new Prestamo(null, new Libro("1", "T", "A", 1), LocalDate.now(), "DEVUELTO");
        when(prestamoRepo.findById(1L)).thenReturn(Optional.of(p));
        assertThrows(ReglaNegocioException.class, () -> service.devolverLibro(1L));
    }

    @Test
    void d3_devolucionExitosa() {
        Libro libro = new Libro("1", "T", "A", 1);
        Prestamo p = new Prestamo(null, libro, LocalDate.now(), "ACTIVO");
        when(prestamoRepo.findById(1L)).thenReturn(Optional.of(p));
        when(prestamoRepo.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));

        Prestamo resultado = service.devolverLibro(1L);

        assertEquals("DEVUELTO", resultado.getEstado());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }
}
