package pe.edu.utp.techlab.security;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.CourseApiExceptionHandler;
import pe.edu.utp.techlab.controller.CourseController;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.service.CourseService;

/** Frontera de la API: Basic real contra un UserDetailsService simulado; solo lectura. */
@WebMvcTest({
    CourseController.class,
    CourseApiExceptionHandler.class
})
@Import(SecurityConfig.class)
class ApiSecurityTests {
    private static final String PASSWORD = "solo-prueba-14!";
    private static final String BODY = """
        {"titulo":"Seguridad API","horas":24,"categoriaId":2}
        """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CourseService service;

    @MockitoBean
    private UserDetailsService users;

    @Autowired
    private PasswordEncoder encoder;

    @BeforeEach
    void prepararIdentidades() {
        // willAnswer: un User nuevo por llamada (Spring Security borra la clave tras autenticar).
        given(users.loadUserByUsername("docente")).willAnswer(inv -> User.withUsername("docente")
            .password(encoder.encode(PASSWORD)).roles("USER", "ADMIN").build());
        given(users.loadUserByUsername("estudiante")).willAnswer(inv -> User.withUsername("estudiante")
            .password(encoder.encode(PASSWORD)).roles("USER").build());
        given(service.buscar("", null, null)).willReturn(List.of(
            new CourseDto(1L, "Spring Boot", 32, 2L, "Back-end")
        ));
    }

    @Test
    void apiSinCredencialesResponde401() throws Exception {
        mvc.perform(get("/api/v1/cursos"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().exists("WWW-Authenticate"));
    }

    @Test
    void apiConBasicUserResponde200() throws Exception {
        mvc.perform(get("/api/v1/cursos").with(httpBasic("estudiante", PASSWORD)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].titulo").value("Spring Boot"));
    }

    @Test
    void apiConBasicAdminResponde200() throws Exception {
        mvc.perform(get("/api/v1/cursos").with(httpBasic("docente", PASSWORD)))
            .andExpect(status().isOk());
    }

    @Test
    void headTambienEsLectura() throws Exception {
        mvc.perform(head("/api/v1/cursos").with(httpBasic("estudiante", PASSWORD)))
            .andExpect(status().isOk());
    }

    @Test
    void apiConClaveIncorrectaResponde401() throws Exception {
        mvc.perform(get("/api/v1/cursos")
                .with(httpBasic("docente", "incorrecta")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void escriturasDenegadasInclusoParaAdmin() throws Exception {
        mvc.perform(post("/api/v1/cursos").with(httpBasic("docente", PASSWORD))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/cursos/1").with(httpBasic("docente", PASSWORD))
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/cursos/1").with(httpBasic("docente", PASSWORD)))
            .andExpect(status().isForbidden());
    }

    @Test
    void escrituraAnonimaResponde401() throws Exception {
        mvc.perform(post("/api/v1/cursos")
                .contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void apiNoCreaSesion() throws Exception {
        mvc.perform(get("/api/v1/cursos").with(httpBasic("estudiante", PASSWORD)))
            .andExpect(status().isOk())
            .andExpect(result -> assertNull(
                result.getRequest().getSession(false),
                "La cadena API es STATELESS y no debe crear HttpSession"));
    }
}
