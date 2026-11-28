package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Flujo completo con H2 (src/test/resources/application.properties) y datos controlados. */
@SpringBootTest
class FlujoPrestamoIT {

    @Autowired
    private WebApplicationContext contexto;
    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private EstudianteRepository estudianteRepository;
    @Autowired
    private PrestamoRepository prestamoRepository;

    private MockMvc mockMvc;
    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void datosControlados() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        libro = libroRepository.save(new Libro("ISBN-IT-1", "Clean Code", "Martin", 2));
        estudiante = estudianteRepository.save(new Estudiante("Ana", "70000001", "ACTIVO"));
    }

    @Test
    void registrarPrestamo_bajaUnEjemplar() throws Exception {
        mockMvc.perform(post("/api/prestamos")
                        .param("estudianteId", estudiante.getId().toString())
                        .param("libroId", libro.getId().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));

        assertEquals(1, libroRepository.findById(libro.getId()).get().getEjemplaresDisponibles());
    }

    @Test
    void registrarPrestamo_sinEjemplares_seRechaza() throws Exception {
        libro.setEjemplaresDisponibles(0);
        libroRepository.save(libro);

        mockMvc.perform(post("/api/prestamos")
                        .param("estudianteId", estudiante.getId().toString())
                        .param("libroId", libro.getId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("No hay ejemplares disponibles"));

        assertEquals(0, prestamoRepository.count());
    }

    @Test
    void devolver_restituyeElEjemplar() throws Exception {
        mockMvc.perform(post("/api/prestamos")
                .param("estudianteId", estudiante.getId().toString())
                .param("libroId", libro.getId().toString()));
        Prestamo prestamo = prestamoRepository.findAll().get(0);

        mockMvc.perform(put("/api/prestamos/" + prestamo.getId() + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));

        assertEquals(2, libroRepository.findById(libro.getId()).get().getEjemplaresDisponibles());
    }

    @Test
    void devolver_prestamoInexistente_404() throws Exception {
        mockMvc.perform(put("/api/prestamos/9999/devolucion"))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrarLibroYEstudiante_porApi_yRechazoDeDuplicados() throws Exception {
        String libroJson = "{\"isbn\":\"ISBN-API\",\"titulo\":\"T\",\"autor\":\"A\",\"ejemplaresDisponibles\":1}";
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(libroJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"));
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(libroJson))
                .andExpect(status().isBadRequest());

        String estJson = "{\"nombre\":\"Luis\",\"dni\":\"70000002\"}";
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON).content(estJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON).content(estJson))
                .andExpect(status().isBadRequest());
    }
}
