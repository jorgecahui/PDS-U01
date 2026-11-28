package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.repository.EstudianteRepository;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    public Estudiante registrar(Estudiante estudiante) {
        boolean dniExistente = estudiante.getDni() != null
                && !estudiante.getDni().isBlank()
                && estudianteRepository.existsByDni(estudiante.getDni());
        EstudianteValidator.validar(estudiante, dniExistente);
        estudiante.setEstado("ACTIVO");
        return estudianteRepository.save(estudiante);
    }
}
