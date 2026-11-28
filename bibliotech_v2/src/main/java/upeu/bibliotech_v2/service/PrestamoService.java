package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class PrestamoService {

    private final EstudianteRepository estudianteRepository;
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public PrestamoService(
            EstudianteRepository estudianteRepository,
            LibroRepository libroRepository,
            PrestamoRepository prestamoRepository) {

        this.estudianteRepository = estudianteRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    /** RN-03. Decisiones en orden: D1 libro existe, D2 ejemplares, D3 estudiante ACTIVO, D4 menos de 3 activos. */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {

        Optional<Libro> libroOpt = libroRepository.findById(libroId);
        if (libroOpt.isEmpty()) {                                              // D1
            throw new RecursoNoEncontradoException("El libro no existe");
        }
        Libro libro = libroOpt.get();

        if (libro.getEjemplaresDisponibles() <= 0) {                           // D2
            throw new ReglaNegocioException("No hay ejemplares disponibles");
        }

        Estudiante estudiante = estudianteRepository.findById(estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El estudiante no existe"));

        if (!"ACTIVO".equals(estudiante.getEstado())) {                        // D3
            throw new ReglaNegocioException("El estudiante no está activo");
        }

        if (prestamoRepository.countByEstudianteIdAndEstado(estudianteId, "ACTIVO") >= 3) {  // D4
            throw new ReglaNegocioException("El estudiante ya tiene 3 préstamos activos");
        }

        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);
        libroRepository.save(libro);

        Prestamo prestamo = new Prestamo(estudiante, libro, LocalDate.now(), "ACTIVO");
        return prestamoRepository.save(prestamo);
    }

    /** RN-04. Decisiones: D1 el préstamo existe, D2 el préstamo está ACTIVO. */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(prestamoId);
        if (prestamoOpt.isEmpty()) {                                           // D1
            throw new RecursoNoEncontradoException("El préstamo no existe");
        }
        Prestamo prestamo = prestamoOpt.get();

        if (!"ACTIVO".equals(prestamo.getEstado())) {                          // D2
            throw new ReglaNegocioException("El préstamo ya fue devuelto");
        }

        Libro libro = prestamo.getLibro();
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);
        libroRepository.save(libro);

        prestamo.setEstado("DEVUELTO");
        return prestamoRepository.save(prestamo);
    }
}
