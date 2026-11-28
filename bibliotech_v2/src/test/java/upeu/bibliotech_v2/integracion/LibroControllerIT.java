package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.Controller.LibroController;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibroController.class)
class LibroControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibroService libroService;

    private static final String JSON_VALIDO =
            "{\"isbn\":\"111\",\"titulo\":\"Clean Code\",\"autor\":\"Martin\",\"ejemplaresDisponibles\":3}";

    @Test
    void listar_devuelve200ConEstado() throws Exception {
        when(libroService.listar()).thenReturn(List.of(new Libro("111", "Clean Code", "Martin", 3)));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"))
                .andExpect(jsonPath("$[0].estado").value("DISPONIBLE"));
    }

    @Test
    void registrar_devuelve201() throws Exception {
        when(libroService.registrar(any(Libro.class))).thenReturn(new Libro("111", "Clean Code", "Martin", 3));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("111"));
    }

    @Test
    void registrar_datoInvalido_devuelve400() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenThrow(new ReglaNegocioException("El ISBN es obligatorio"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"X\",\"autor\":\"Y\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El ISBN es obligatorio"));
    }

    @Test
    void obtener_existe_devuelve200() throws Exception {
        when(libroService.obtener(1L)).thenReturn(new Libro("111", "Clean Code", "Martin", 3));

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"));
    }

    @Test
    void registrar_duplicadoEnBase_devuelve400() throws Exception {
        when(libroService.registrar(any(Libro.class)))
                .thenThrow(new DataIntegrityViolationException("isbn duplicado"));

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Datos duplicados o inválidos"));
    }

    @Test
    void obtener_noExiste_devuelve404() throws Exception {
        when(libroService.obtener(99L)).thenThrow(new RecursoNoEncontradoException("El libro no existe"));

        mockMvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El libro no existe"));
    }
}
