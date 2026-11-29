package pe.edu.utp.techlab.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.exception.InvalidCourseDataException;
import pe.edu.utp.techlab.service.CourseService;

@WebMvcTest({CourseController.class, PortalController.class})
@Import(SecurityConfig.class)
class WebRoutesTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CourseService service;

    @MockitoBean
    private UserDetailsService users;

    @Autowired
    private PasswordEncoder encoder;

    private static final String PASSWORD = "solo-prueba-14!";
    private static final RequestPostProcessor DOCENTE = httpBasic("docente", PASSWORD);

    private final CourseDto html = new CourseDto(1L, "HTML y CSS", 12, "Frontend");
    private final CourseDto bootstrap = new CourseDto(2L, "Bootstrap", 16, "Frontend");
    private final CourseDto spring = new CourseDto(3L, "Spring Boot", 20, "Backend");

    @BeforeEach
    void prepararDatos() {
        // Identidad simulada con hash BCrypt real. willAnswer crea un User nuevo por llamada:
        // Spring Security borra la clave del principal tras autenticar y el objeto no se reutiliza.
        given(users.loadUserByUsername("docente")).willAnswer(inv -> User.withUsername("docente")
            .password(encoder.encode(PASSWORD)).roles("USER").build());
        given(service.buscar("", null, null)).willReturn(List.of(html, bootstrap, spring));
        given(service.buscar("SPRING", null, null)).willReturn(List.of(spring));
        given(service.buscarPorId(2L)).willReturn(Optional.of(bootstrap));
        given(service.buscarPorId(999L)).willReturn(Optional.empty());
    }

    @Test
    void listadoYFiltroFuncionan() throws Exception {
        mvc.perform(get("/api/v1/cursos").with(DOCENTE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));

        mvc.perform(get("/api/v1/cursos").with(DOCENTE).param("q", "SPRING"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(3));
    }

    @Test
    void detalleYErroresUsanEstadosHttp() throws Exception {
        mvc.perform(get("/api/v1/cursos/2").with(DOCENTE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Bootstrap"));

        mvc.perform(get("/api/v1/cursos/999").with(DOCENTE))
            .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/cursos/abc").with(DOCENTE))
            .andExpect(status().isBadRequest());

        // El controlador REST delega la regla de 60 caracteres en el servicio (simulado aquí).
        given(service.buscar("x".repeat(61), null, null))
            .willThrow(new InvalidCourseDataException("La búsqueda admite hasta 60 caracteres"));
        mvc.perform(get("/api/v1/cursos").with(DOCENTE).param("q", "x".repeat(61)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void escrituraApiDenegadaYRedireccion() throws Exception {
        // Semana 14: la cadena API deniega todo método distinto de GET/HEAD antes del controlador.
        // El 405 del controlador se conserva en CourseControllerTests (aislado).
        mvc.perform(delete("/api/v1/cursos").with(DOCENTE))
            .andExpect(status().isForbidden());

        mvc.perform(get("/portal"))
            .andExpect(status().isFound())
            .andExpect(redirectedUrl("/cursos"));
    }
}
