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
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroEstudianteServiceTest {

    @Mock
    private LibroRepository libroRepository;
    @Mock
    private EstudianteRepository estudianteRepository;

    @InjectMocks
    private LibroService libroService;
    @InjectMocks
    private EstudianteService estudianteService;

    @Test
    void registrarLibro_valido_guarda() {
        Libro libro = new Libro("111", "T", "A", 2);
        when(libroRepository.existsByIsbn("111")).thenReturn(false);
        when(libroRepository.save(libro)).thenReturn(libro);

        Libro guardado = libroService.registrar(libro);

        assertSame(libro, guardado);
        verify(libroRepository).save(libro);
    }

    @Test
    void registrarLibro_isbnDuplicado_noGuarda() {
        Libro libro = new Libro("111", "T", "A", 2);
        when(libroRepository.existsByIsbn("111")).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void registrarLibro_sinIsbn_noGuarda() {
        Libro libro = new Libro(null, "T", "A", 2);

        assertThrows(ReglaNegocioException.class, () -> libroService.registrar(libro));
        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void listarYObtener() {
        Libro libro = new Libro("111", "T", "A", 2);
        when(libroRepository.findAll()).thenReturn(List.of(libro));
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals(1, libroService.listar().size());
        assertSame(libro, libroService.obtener(1L));
        assertThrows(RecursoNoEncontradoException.class, () -> libroService.obtener(2L));
    }

    @Test
    void registrarEstudiante_valido_quedaActivo() {
        Estudiante e = new Estudiante("Ana", "12345678", "INACTIVO");
        when(estudianteRepository.existsByDni("12345678")).thenReturn(false);
        when(estudianteRepository.save(e)).thenReturn(e);

        Estudiante guardado = estudianteService.registrar(e);

        assertEquals("ACTIVO", guardado.getEstado());
        verify(estudianteRepository).save(e);
    }

    @Test
    void registrarEstudiante_dniDuplicado_noGuarda() {
        Estudiante e = new Estudiante("Ana", "12345678", null);
        when(estudianteRepository.existsByDni("12345678")).thenReturn(true);

        assertThrows(ReglaNegocioException.class, () -> estudianteService.registrar(e));
        verify(estudianteRepository, never()).save(any(Estudiante.class));
    }

    @Test
    void registrarEstudiante_sinDni_noGuarda() {
        Estudiante e = new Estudiante("Ana", null, null);

        assertThrows(ReglaNegocioException.class, () -> estudianteService.registrar(e));
        verify(estudianteRepository, never()).save(any(Estudiante.class));
    }
}
