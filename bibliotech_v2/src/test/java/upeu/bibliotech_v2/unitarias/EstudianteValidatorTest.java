package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.Test;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.service.EstudianteValidator;

import static org.junit.jupiter.api.Assertions.*;

/** RN-02. Patrón AAA. */
class EstudianteValidatorTest {

    @Test
    void estudianteValido_noLanzaExcepcion() {
        // Arrange
        Estudiante e = new Estudiante("Ana Quispe", "12345678", "ACTIVO");
        // Act + Assert
        assertDoesNotThrow(() -> EstudianteValidator.validar(e, false));
    }

    @Test
    void dniVacio_seRechaza() {
        // Arrange
        Estudiante e = new Estudiante("Ana Quispe", "", "ACTIVO");
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> EstudianteValidator.validar(e, false));
        // Assert
        assertEquals("El DNI es obligatorio", ex.getMessage());
    }

    @Test
    void dniDuplicado_seRechaza() {
        // Arrange
        Estudiante e = new Estudiante("Ana Quispe", "12345678", "ACTIVO");
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> EstudianteValidator.validar(e, true));
        // Assert
        assertEquals("El DNI ya está registrado", ex.getMessage());
    }

    @Test
    void nombreVacio_seRechaza() {
        // Arrange
        Estudiante e = new Estudiante(" ", "12345678", "ACTIVO");
        // Act
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> EstudianteValidator.validar(e, false));
        // Assert
        assertEquals("El nombre es obligatorio", ex.getMessage());
    }
}
