package upeu.bibliotech_v2.mockito;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceTest {

    @Mock
    private EstudianteRepository estudianteRepository;
    @Mock
    private LibroRepository libroRepository;
    @Mock
    private PrestamoRepository prestamoRepository;

    @InjectMocks
    private PrestamoService prestamoService;

    @Test
    void registrarPrestamo_exitoso_bajaEjemplarYGuarda() {
        // Arrange
        Libro libro = new Libro("111", "Clean Code", "Martin", 3);
        Estudiante estudiante = new Estudiante("Ana", "12345678", "ACTIVO");
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(2L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(2L, "ACTIVO")).thenReturn(1L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Prestamo resultado = prestamoService.registrarPrestamo(2L, 1L);

        // Assert
        assertEquals("ACTIVO", resultado.getEstado());
        assertEquals(2, libro.getEjemplaresDisponibles());
        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamo_libroNoExiste_rechazaYNoGuarda() {
        // Arrange
        when(libroRepository.findById(1L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.registrarPrestamo(2L, 1L));
        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamo_sinEjemplares_rechazaYNoGuarda() {
        // Arrange
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro("111", "T", "A", 0)));

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(2L, 1L));

        // Assert
        assertEquals("No hay ejemplares disponibles", ex.getMessage());
        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamo_estudianteNoExiste_rechazaYNoGuarda() {
        // Arrange
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro("111", "T", "A", 2)));
        when(estudianteRepository.findById(2L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.registrarPrestamo(2L, 1L));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamo_estudianteInactivo_rechazaYNoGuarda() {
        // Arrange
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro("111", "T", "A", 2)));
        when(estudianteRepository.findById(2L)).thenReturn(Optional.of(new Estudiante("Ana", "1", "INACTIVO")));

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(2L, 1L));

        // Assert
        assertEquals("El estudiante no está activo", ex.getMessage());
        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    void registrarPrestamo_conTresActivos_rechazaYNoGuarda() {
        // Arrange
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro("111", "T", "A", 2)));
        when(estudianteRepository.findById(2L)).thenReturn(Optional.of(new Estudiante("Ana", "1", "ACTIVO")));
        when(prestamoRepository.countByEstudianteIdAndEstado(2L, "ACTIVO")).thenReturn(3L);

        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(2L, 1L));

        // Assert
        assertEquals("El estudiante ya tiene 3 préstamos activos", ex.getMessage());
        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    void devolverLibro_exitoso_subeEjemplarYMarcaDevuelto() {
        // Arrange
        Libro libro = new Libro("111", "T", "A", 0);
        Prestamo prestamo = new Prestamo(null, libro, LocalDate.now(), "ACTIVO");
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Prestamo resultado = prestamoService.devolverLibro(5L);

        // Assert
        assertEquals("DEVUELTO", resultado.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(prestamo);
    }

    @Test
    void devolverLibro_noExiste_rechazaYNoGuarda() {
        // Arrange
        when(prestamoRepository.findById(5L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolverLibro(5L));
        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }

    @Test
    void devolverLibro_yaDevuelto_rechazaYNoGuarda() {
        // Arrange
        Prestamo prestamo = new Prestamo(null, new Libro("111", "T", "A", 1), LocalDate.now(), "DEVUELTO");
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo));

        // Act + Assert
        assertThrows(ReglaNegocioException.class, () -> prestamoService.devolverLibro(5L));
        verify(libroRepository, never()).save(any(Libro.class));
        verify(prestamoRepository, never()).save(any(Prestamo.class));
    }
}
