package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.LibroValidator;

import static org.junit.jupiter.api.Assertions.*;

/** RN-01. Patrón AAA. CP01-CP06 (válido, ISBN vacío, ISBN duplicado, título vacío, ejemplares negativos, borde 0). */
class LibroValidatorTest {

    @Test
    void cp01_libroValido_noLanzaExcepcion() {
        // Arrange
        Libro libro = new Libro("978-0-13-468599-1", "Clean Code", "Robert Martin", 5);
        // Act + Assert
        assertDoesNotThrow(() -> LibroValidator.validar(libro, false));
    }

    @Test
    void cp02_isbnVacio_seRechaza() {
        // Arrange
        Libro libro = new Libro("", "Clean Code", "Robert Martin", 5);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> LibroValidator.validar(libro, false));
        // Assert
        assertEquals("El ISBN es obligatorio", ex.getMessage());
    }

    @Test
    void cp02b_isbnNulo_seRechaza() {
        // Arrange
        Libro libro = new Libro(null, "Clean Code", "Robert Martin", 5);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> LibroValidator.validar(libro, false));
        // Assert
        assertEquals("El ISBN es obligatorio", ex.getMessage());
    }

    @Test
    void cp03_isbnDuplicado_seRechaza() {
        // Arrange
        Libro libro = new Libro("111", "Clean Code", "Robert Martin", 5);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> LibroValidator.validar(libro, true));
        // Assert
        assertEquals("El ISBN ya está registrado", ex.getMessage());
    }

    @Test
    void cp04_tituloVacio_seRechaza() {
        // Arrange
        Libro libro = new Libro("111", "  ", "Robert Martin", 5);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> LibroValidator.validar(libro, false));
        // Assert
        assertEquals("El título es obligatorio", ex.getMessage());
    }

    @Test
    void cp04b_autorVacio_seRechaza() {
        // Arrange
        Libro libro = new Libro("111", "Clean Code", null, 5);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> LibroValidator.validar(libro, false));
        // Assert
        assertEquals("El autor es obligatorio", ex.getMessage());
    }

    @Test
    void cp05_ejemplaresNegativos_seRechaza() {
        // Arrange
        Libro libro = new Libro("111", "Clean Code", "Robert Martin", -1);
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> LibroValidator.validar(libro, false));
        // Assert
        assertEquals("Los ejemplares no pueden ser negativos", ex.getMessage());
    }

    @Test
    void cp06_ejemplaresCero_esValidoYQuedaNoDisponible() {
        // Arrange
        Libro libro = new Libro("111", "Clean Code", "Robert Martin", 0);
        // Act
        LibroValidator.validar(libro, false);
        // Assert
        assertEquals("NO DISPONIBLE", libro.getEstado());
    }

    @Test
    void estadoDisponible_cuandoHayEjemplares() {
        // Arrange
        Libro libro = new Libro("111", "Clean Code", "Robert Martin", 1);
        // Act
        String estado = libro.getEstado();
        // Assert
        assertEquals("DISPONIBLE", estado);
    }
}
