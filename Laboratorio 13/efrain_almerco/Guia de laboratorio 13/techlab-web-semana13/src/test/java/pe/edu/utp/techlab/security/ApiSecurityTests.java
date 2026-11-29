package pe.edu.utp.techlab.security;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.techlab.config.SecurityConfig;
import pe.edu.utp.techlab.controller.CourseApiExceptionHandler;
import pe.edu.utp.techlab.controller.CourseController;
import pe.edu.utp.techlab.dto.CourseDto;
import pe.edu.utp.techlab.service.CourseService;

@WebMvcTest({
    CourseController.class,
    CourseApiExceptionHandler.class
})
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "app.security.demo-username=docente",
    "app.security.demo-password=Laboratorio-S13-Temporal!"
})
class ApiSecurityTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CourseService service;

    @Test
    void apiSinCredencialesResponde401() throws Exception {
        mvc.perform(get("/api/v1/cursos"))
            .andExpect(status().isUnauthorized())
            .andExpect(header().exists("WWW-Authenticate"));
    }

    @Test
    void apiConCredencialesCorrectasResponde200() throws Exception {
        // CourseController de este proyecto invoca buscar(q, minHoras, categoriaId).
        given(service.buscar("", null, null)).willReturn(List.of(
            new CourseDto(1L, "Spring Boot", 32, 2L, "Back-end")
        ));

        mvc.perform(get("/api/v1/cursos")
                .with(httpBasic(
                    "docente",
                    "Laboratorio-S13-Temporal!"
                )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].titulo").value("Spring Boot"));
    }

    @Test
    void apiConClaveIncorrectaResponde401() throws Exception {
        mvc.perform(get("/api/v1/cursos")
                .with(httpBasic("docente", "incorrecta")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void apiNoCreaSesion() throws Exception {
        given(service.buscar("", null, null)).willReturn(List.of());

        mvc.perform(get("/api/v1/cursos")
                .with(httpBasic("docente", "Laboratorio-S13-Temporal!")))
            .andExpect(status().isOk())
            .andExpect(result -> assertNull(
                result.getRequest().getSession(false),
                "La cadena API es STATELESS y no debe crear HttpSession"));
    }
}
