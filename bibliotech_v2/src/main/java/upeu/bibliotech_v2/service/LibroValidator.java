package upeu.bibliotech_v2.service;

import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;

/** RN-01: ISBN obligatorio y único; título y autor obligatorios; ejemplares >= 0. */
public final class LibroValidator {

    private LibroValidator() {
    }

    public static void validar(Libro libro, boolean isbnExistente) {
        if (libro.getIsbn() == null || libro.getIsbn().isBlank()) {
            throw new ReglaNegocioException("El ISBN es obligatorio");
        }
        if (isbnExistente) {
            throw new ReglaNegocioException("El ISBN ya está registrado");
        }
        if (libro.getTitulo() == null || libro.getTitulo().isBlank()) {
            throw new ReglaNegocioException("El título es obligatorio");
        }
        if (libro.getAutor() == null || libro.getAutor().isBlank()) {
            throw new ReglaNegocioException("El autor es obligatorio");
        }
        if (libro.getEjemplaresDisponibles() < 0) {
            throw new ReglaNegocioException("Los ejemplares no pueden ser negativos");
        }
    }
}
