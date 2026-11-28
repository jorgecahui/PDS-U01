package upeu.bibliotech_v2.service;

import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;

/** RN-02: DNI obligatorio y único; nombre obligatorio. */
public final class EstudianteValidator {

    private EstudianteValidator() {
    }

    public static void validar(Estudiante estudiante, boolean dniExistente) {
        if (estudiante.getDni() == null || estudiante.getDni().isBlank()) {
            throw new ReglaNegocioException("El DNI es obligatorio");
        }
        if (dniExistente) {
            throw new ReglaNegocioException("El DNI ya está registrado");
        }
        if (estudiante.getNombre() == null || estudiante.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre es obligatorio");
        }
    }
}
