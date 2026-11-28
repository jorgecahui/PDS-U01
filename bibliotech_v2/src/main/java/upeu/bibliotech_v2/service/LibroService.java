package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.repository.LibroRepository;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Libro obtener(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El libro no existe"));
    }

    public Libro registrar(Libro libro) {
        boolean isbnExistente = libro.getIsbn() != null
                && !libro.getIsbn().isBlank()
                && libroRepository.existsByIsbn(libro.getIsbn());
        LibroValidator.validar(libro, isbnExistente);
        return libroRepository.save(libro);
    }
}
